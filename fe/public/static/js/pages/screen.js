// Generic list screen: filters + AG Grid (paged to the screen height) over GET /api/screens/{screen}.
import { api } from '../api.js';
import { el, esc } from '../dom.js';
import { createDataGrid } from '../grid.js';
import { SCREENS } from '../screens.js';
import { confirmModal, openFormModal, openRecordModal } from '../modal.js';

function optionPairs(filter, lists) {
  const o = filter.options;
  if (Array.isArray(o)) return o;
  const rows = lists[o.list] || [];
  const pick = (spec, row) => (typeof spec === 'function' ? spec(row) : row[spec]);
  const seen = new Set();
  return rows
    .map((row) => [String(pick(o.value, row) ?? ''), String(pick(o.label, row) ?? '')])
    .filter(([v]) => v !== '' && !seen.has(v) && seen.add(v));
}

function filterControl(f) {
  const id = `f-${f.name}`;
  const label = `<label for="${id}">${esc(f.label)}</label>`;
  if (f.type === 'select') {
    const first = f.required ? '' : `<option value="${esc(f.allValue ?? '')}">${esc(f.all || '전체')}</option>`;
    return `${label}<select id="${id}" class="select" name="${f.name}" style="max-width:280px">${first}</select>`;
  }
  const type = f.type === 'date' ? 'date' : 'text';
  return `${label}<input id="${id}" class="input" type="${type}" name="${f.name}" placeholder="${esc(f.placeholder || '')}" style="${type === 'text' ? 'width:160px' : ''}">`;
}

/** Target is a legacy JSP path (string) or a migrated SPA screen ({ route }). */
function go(target, onNavigate) {
  if (typeof target === 'object' && target.route && onNavigate?.(target.route)) return;
  if (typeof target === 'object' && target.route) window.location.hash = `#${target.route}`;
  else api.openLegacy(target);
}

function recordFields(columns, row) {
  return columns.filter((column) => column.field || column.valueGetter).map((column) => {
    let value = column.valueGetter ? column.valueGetter({ data: row }) : row[column.field];
    if (column.valueFormatter) value = column.valueFormatter({ value, data: row });
    return { label: column.headerName || column.field, value };
  });
}

export function renderScreen(screenKey, options = {}) {
  const cfg = SCREENS[screenKey];

  return (view) => {
    const state = { page: 1, size: 10, filters: { ...(options.initialFilters || {}) } };
    let optionsLoaded = false;

    const actions = (cfg.actions || []).map((a, i) =>
      `<button class="btn ${a.primary ? 'btn-primary' : 'btn-neutral'}" type="button" data-action="${i}">${esc(a.label)}</button>`).join('');

    view.innerHTML = `
      <div class="page-head">
        <div><h1>${esc(cfg.title)}</h1><p>${esc(cfg.note || '행을 클릭하면 상세 정보를 팝업으로 확인합니다.')}</p></div>
        <div class="toolbar" style="margin:0">${actions}</div>
      </div>
      <div class="card">
        ${cfg.filters.length ? `<form class="toolbar">${cfg.filters.map(filterControl).join('')}
          <button class="btn btn-primary" type="submit">검색</button>
          <button class="btn btn-neutral" type="reset">초기화</button></form>` : ''}
        <div id="grid"></div>
      </div>`;

    const form = view.querySelector('form');
    const columns = [
      {
        headerName: '#', width: 70, maxWidth: 80, sortable: false, resizable: false, cellClass: 'num',
        valueGetter: (p) => (state.total != null ? state.total - (state.page - 1) * state.size - p.node.rowIndex : p.node.rowIndex + 1),
      },
      ...cfg.columns.map((c) => ({ minWidth: 100, ...c })),
      ...(cfg.rowActions ? [{
        headerName: '관리', sortable: false, resizable: false, cellClass: 'actions-cell',
        width: 24 + cfg.rowActions.length * 92,
        cellRenderer: (p) => {
          if (!p.data) return '';
          const wrap = document.createElement('span');
          wrap.className = 'row-actions';
          cfg.rowActions.filter((a) => !a.when || a.when(p.data)).forEach((a) => {
            const b = document.createElement('button');
            b.type = 'button';
            b.className = `btn btn-sm ${a.style === 'danger' ? 'btn-danger' : a.style === 'primary' ? 'btn-primary' : 'btn-neutral'}`;
            b.textContent = typeof a.label === 'function' ? a.label(p.data) : a.label;
            b.addEventListener('click', (e) => { e.stopPropagation(); runRowAction(a, p.data); });
            wrap.append(b);
          });
          return wrap;
        },
      }] : []),
    ];

    /** Legacy per-row operations (취소처리, 평가, 메인노출 …): optional modal form, then multipart POST to the legacy endpoint. */
    async function runRowAction(a, row) {
      let values = {};
      if (a.fields?.length) {
        values = await openFormModal({ title: typeof a.title === 'function' ? a.title(row) : (a.title || a.label), fields: a.fields.map((f) => ({ ...f, value: typeof f.value === 'function' ? f.value(row) : f.value })), submitLabel: a.submitLabel || '저장', danger: a.style === 'danger' });
        if (!values) return;
      } else if (a.confirm) {
        const message = typeof a.confirm === 'function' ? a.confirm(row) : a.confirm;
        if (!await confirmModal(a.label || '작업 확인', message, { danger: a.style === 'danger' })) return;
      }
      try {
        const fd = new FormData();
        Object.entries(a.payload(row, state.filters, values)).forEach(([k, v]) => fd.set(k, v ?? ''));
        await api.postLegacy(a.url, fd);
        load();
      } catch (err) {
        alert(err.message);
      }
    }

    const grid = createDataGrid(view.querySelector('#grid'), {
      columnDefs: columns,
      onRowClicked: (row) => options.directOpen && cfg.open ? go(cfg.open(row, state.filters), options.onNavigate) : openRecordModal({
        title: cfg.title,
        subtitle: String(row.title || row.name || row.username || row.userid || row.code || ''),
        fields: recordFields(cfg.columns, row),
        onEdit: cfg.open ? () => go(cfg.open(row, state.filters), options.onNavigate) : undefined,
      }),
      gridOptions: cfg.rowHeight ? { rowHeight: cfg.rowHeight } : {},
      onPage: (p) => { state.page = p; load(); },
      onPageSize: (size) => {
        state.page = Math.floor(((state.page - 1) * state.size) / size) + 1;
        state.size = size;
        load();
      },
    });
    state.size = grid.pageSize;

    view.querySelectorAll('[data-action]').forEach((b) => b.addEventListener('click', () => {
      const a = cfg.actions[Number(b.dataset.action)];
      if (a.route) go({ route: typeof a.route === 'function' ? a.route(state.filters) : a.route }, options.onNavigate);
      else go(typeof a.legacy === 'function' ? a.legacy(state.filters) : a.legacy, options.onNavigate);
    }));

    if (form) {
      form.addEventListener('submit', (e) => {
        e.preventDefault();
        state.filters = Object.fromEntries(new FormData(form).entries());
        state.page = 1;
        load();
      });
      form.addEventListener('reset', () => setTimeout(() => {
        selectRequiredDefaults();
        form.requestSubmit();
      }, 0));
    }

    function fillOptions(lists) {
      cfg.filters.filter((f) => f.type === 'select').forEach((f) => {
        const select = form.elements[f.name];
        optionPairs(f, lists).forEach(([value, label]) => select.append(el(`<option value="${esc(value)}">${esc(label)}</option>`)));
        if (state.filters[f.name]) select.value = state.filters[f.name];
      });
      optionsLoaded = true;
    }

    /** Screens such as 게시물 관리 list nothing until a category is chosen: pick the first one. */
    function selectRequiredDefaults() {
      let changed = false;
      cfg.filters.filter((f) => f.required).forEach((f) => {
        const select = form.elements[f.name];
        if (!select.value && select.options.length) select.selectedIndex = 0;
        // The browser auto-selects the first option, so compare with what was actually queried.
        if (select.value && select.value !== state.filters[f.name]) changed = true;
      });
      if (changed) state.filters = Object.fromEntries(new FormData(form).entries());
      return changed;
    }

    async function load() {
      grid.loading();
      try {
        const data = await api.get(`/api/screens/${screenKey}`, { ...state.filters, page: state.page, displayRowCount: state.size });
        if (!optionsLoaded && form) {
          fillOptions(data.lists);
          if (selectRequiredDefaults()) { load(); return; }
        }
        state.total = data.totalItems;
        const rows = data.lists[cfg.listKey] || [];
        grid.setData(rows, data.totalPages != null
          ? { page: data.page, totalPages: data.totalPages, totalItems: data.totalItems }
          : { page: 1, totalPages: 1, totalItems: rows.length });
      } catch (err) {
        grid.showMessage(err.message);
      }
    }

    load();
    return () => grid.destroy();
  };
}
