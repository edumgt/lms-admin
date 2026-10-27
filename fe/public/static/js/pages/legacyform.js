// Config-driven detail/form screen.
// Read: GET /api/screens/{readScreen} (legacy controller -> JSON objects/lists).
// Save/delete: migrated forms use JWT-protected /api/content endpoints; remaining forms continue
// through the legacy bridge until their write APIs are migrated. Configs live in ../forms.js.
import { api, auth } from '../api.js';
import { esc } from '../dom.js';
import { createDataGrid } from '../grid.js';

function valueOf(field, record) {
  if (typeof field.value === 'function') return field.value(record || {});
  const key = field.source || field.name;
  return record?.[key] ?? field.default ?? '';
}

function optionPairs(field, lists) {
  if (typeof field.options === 'function') return field.options();
  if (Array.isArray(field.options)) return field.options;
  const rows = lists[field.options.list] || [];
  return rows.map((r) => [String(r[field.options.value] ?? ''), String(r[field.options.label] ?? '')]);
}

const truthy = (v) => ['on', 'Y', 'y', '1', 'true', true, 1].includes(v);

function control(field, record, lists, isNew) {
  const id = `f-${field.name}`;
  const v = valueOf(field, record);
  const ro = field.readonly === true || (field.readonly === 'edit' && !isNew);
  const req = field.required ? 'required' : '';
  switch (field.type) {
    case 'static':
      return `<div class="static">${esc(v === '' ? '-' : v)}</div>`;
    case 'textarea':
      return `<textarea id="${id}" class="input textarea" name="${field.name}" rows="${field.rows || 4}" ${req} ${ro ? 'readonly' : ''}>${esc(v)}</textarea>`;
    case 'select': {
      const opts = optionPairs(field, lists).map(([val, label]) =>
        `<option value="${esc(val)}" ${String(v) === String(val) ? 'selected' : ''}>${esc(label)}</option>`).join('');
      const blank = field.placeholder ? `<option value="">${esc(field.placeholder)}</option>` : '';
      return `<select id="${id}" class="select" name="${field.name}" ${req} ${ro ? 'disabled' : ''}>${blank}${opts}</select>`;
    }
    case 'checkboxes':
      return `<div class="checks">${field.items.map((it) => {
        const checked = typeof it.checked === 'function' ? it.checked(record || {}) : truthy(record?.[it.name]);
        return `<label class="check"><input type="checkbox" name="${it.name}" value="${esc(it.value ?? 'on')}" ${checked ? 'checked' : ''}
                ${it.mirror ? `data-mirror="${it.mirror}" data-on="${esc(it.on ?? 'on')}" data-off="${esc(it.off ?? 'off')}"` : ''}> ${esc(it.text)}</label>`;
      }).join('')}</div>`;
    case 'file': {
      const current = field.preview ? field.preview(record || {}) : null;
      const isImg = current && /\.(png|jpe?g|gif|webp|bmp)$/i.test(current);
      const now = current
        ? (isImg ? `<a href="${esc(current)}" target="_blank" rel="noopener"><img class="file-preview" src="${esc(current)}" alt=""></a>`
          : `<a href="${esc(current)}" target="_blank" rel="noopener">${esc(current.split('/').pop())}</a>`)
        : '<span class="hint">등록된 파일 없음</span>';
      return `<div class="stack">${now}<input id="${id}" type="file" name="${field.name}" ${field.accept ? `accept="${field.accept}"` : ''}></div>`;
    }
    default: {
      const type = field.type === 'number' ? 'number' : field.type === 'date' ? 'date' : 'text';
      return `<input id="${id}" class="input" type="${type}" name="${field.name}" value="${esc(v)}" ${req} ${ro ? 'readonly' : ''}
                     placeholder="${esc(field.placeholder || '')}" ${field.maxlength ? `maxlength="${field.maxlength}"` : ''}>`;
    }
  }
}

/** Multipart POST to a legacy endpoint. Legacy handlers answer with a redirect on success. */
async function postLegacy(url, formData) {
  await api.post('/api/auth/legacy-session'); // legacy code reads the admin from the session
  const res = await fetch(`/${url}`, {
    method: 'POST',
    body: formData,
    credentials: 'same-origin',
    redirect: 'manual',
    headers: { Authorization: `Bearer ${auth.token}` },
  });
  if (res.type === 'opaqueredirect' || res.ok) return;
  throw new Error(`저장하지 못했습니다. (${res.status}) 입력값을 확인하세요.`);
}

function restPath(resource, id = '') {
  return `/api/content/${resource}${id === '' ? '' : `/${encodeURIComponent(id)}`}`;
}

export function renderLegacyForm(cfg) {
  return async (view, id, query = {}) => {
    const isNew = id === 'new';
    const read = isNew ? cfg.create : cfg.read;
    const data = await api.get(`/api/screens/${read.screen}`, read.params ? read.params(id, query) : {});
    const record = isNew ? null : data.objects?.[cfg.object];
    if (!isNew && (!record || Object.keys(record).length === 0)) throw new Error(`${cfg.title} 정보를 찾을 수 없습니다.`);
    const lists = data.lists || {};
    const listHash = typeof cfg.list === 'function' ? cfg.list(query) : cfg.list;
    const canDelete = !isNew && cfg.remove && (!cfg.remove.when || cfg.remove.when(record, data));

    const fields = cfg.fields.filter((f) => !(f.only === 'edit' && isNew) && !(f.only === 'new' && !isNew));
    const extras = (cfg.extra || []).filter((a) => !(a.only === 'edit' && isNew))
      .map((a, i) => `<button class="btn btn-neutral" type="button" data-extra="${i}">${esc(a.label)}</button>`).join('');
    const grids = isNew ? [] : (cfg.grids || []);

    view.innerHTML = `
      <div class="page-head">
        <div><h1>${esc(cfg.title)} ${isNew ? '등록' : '상세'}</h1>${cfg.note ? `<p>${esc(cfg.note)}</p>` : ''}</div>
        ${extras ? `<div class="toolbar" style="margin:0">${extras}</div>` : ''}
      </div>
      <div class="fit-scroll">
      <form class="card form-grid" novalidate>
        ${fields.map((f) => `
          <label for="f-${f.name}">${esc(f.label)}${f.required ? ' <span class="req">*</span>' : ''}</label>
          <div>${control(f, record, lists, isNew)}${f.help ? `<p class="hint">${esc(f.help)}</p>` : ''}</div>`).join('')}
        <p class="form-error" role="alert"></p>
        <div class="form-actions">
          <a class="btn btn-neutral" href="${listHash}">목록</a>
          ${!isNew && cfg.remove ? `<button class="btn btn-danger" type="button" data-act="delete" ${canDelete ? '' : `disabled title="${esc(cfg.remove.blocked || '삭제할 수 없습니다.')}"`}>삭제</button>` : ''}
          ${cfg.readOnly ? '' : '<button class="btn btn-primary" type="submit">저장</button>'}
        </div>
      </form>
      ${grids.map((g, i) => `<div class="card"><h2>${esc(g.title)}</h2><div id="grid-${i}"></div></div>`).join('')}
      </div>`;

    // Long forms scroll inside this box (never the page): size it to the viewport bottom.
    const scroller = view.querySelector('.fit-scroll');
    function fitScroller() {
      const px = (e, prop) => parseFloat(getComputedStyle(e)[prop]) || 0;
      const content = scroller.closest('.content');
      const top = scroller.getBoundingClientRect().top + window.scrollY;
      scroller.style.maxHeight = `${Math.max(240, window.innerHeight - top - px(content, 'paddingBottom'))}px`;
    }
    window.addEventListener('resize', fitScroller);
    fitScroller();

    const form = view.querySelector('form');
    const error = form.querySelector('.form-error');

    const gridApis = grids.map((g, i) => {
      const grid = createDataGrid(view.querySelector(`#grid-${i}`), { columnDefs: g.columns, gridOptions: { domLayout: 'autoHeight' } });
      grid.setData(lists[g.list] || []);
      return grid;
    });

    view.querySelectorAll('[data-extra]').forEach((b) => b.addEventListener('click', () => {
      const a = cfg.extra[Number(b.dataset.extra)];
      if (a.route) window.location.hash = `#${typeof a.route === 'function' ? a.route(record, query) : a.route}`;
      else api.openLegacy(typeof a.legacy === 'function' ? a.legacy(record, query) : a.legacy);
    }));

    function payload() {
      const fd = new FormData(form);
      // values the legacy form carried in hidden inputs (record keys, parent ids …)
      Object.entries(cfg.hidden ? cfg.hidden(record || {}, query, isNew, data) : {}).forEach(([k, v]) => fd.set(k, v ?? ''));
      // disabled selects are not submitted by the browser; keep their values
      form.querySelectorAll('select[disabled]').forEach((s) => fd.set(s.name, s.value));
      // checkbox mirrors: legacy JS copied the checkbox state into a hidden field before submitting
      form.querySelectorAll('input[type="checkbox"][data-mirror]').forEach((c) => fd.set(c.dataset.mirror, c.checked ? c.dataset.on : c.dataset.off));
      if (cfg.beforeSubmit) cfg.beforeSubmit(fd, form, record || {});
      return fd;
    }

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      error.textContent = '';
      const missing = fields.find((f) => f.required && !String(form.elements[f.name]?.value ?? '').trim());
      if (missing) { error.textContent = `${missing.label}을(를) 입력하세요.`; form.elements[missing.name].focus(); return; }
      const submit = form.querySelector('button[type="submit"]');
      submit.disabled = true;
      try {
        if (cfg.apiResource) {
          const recordId = cfg.apiId?.(record || {}) ?? id;
          await api.form(isNew ? 'POST' : 'PUT', restPath(cfg.apiResource, isNew ? '' : recordId), payload());
        } else {
          await postLegacy(isNew && cfg.saveNew ? cfg.saveNew : cfg.save, payload());
        }
        window.location.hash = listHash;
      } catch (err) {
        error.textContent = err.message;
      } finally {
        submit.disabled = false;
      }
    });

    form.querySelector('[data-act="delete"]')?.addEventListener('click', async () => {
      if (!confirm(cfg.remove.confirm || '삭제하시겠습니까?')) return;
      try {
        if (cfg.apiResource) {
          await api.del(restPath(cfg.apiResource, cfg.apiId(record)));
        } else {
          const url = typeof cfg.remove.url === 'function' ? cfg.remove.url(record, query) : cfg.remove.url;
          await postLegacy(url, payload());
        }
        window.location.hash = listHash;
      } catch (err) {
        error.textContent = err.message.replace('저장하지', '삭제하지');
      }
    });

    return () => { window.removeEventListener('resize', fitScroller); gridApis.forEach((g) => g.destroy()); };
  };
}
