// Config-driven detail/form screen.
// Read: GET /api/screens/{readScreen} (legacy controller -> JSON objects/lists).
// Save/delete: multipart POST to the legacy *Save / *Delete endpoint, so its persistence and file-upload
// logic is reused unchanged. Configs live in ../forms.js.
import { api, auth } from '../api.js';
import { esc } from '../dom.js';
import { createDataGrid } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';

function valueOf(field, record) {
  if (typeof field.value === 'function') return field.value(record || {});
  const key = field.source || field.name;
  return record?.[key] ?? field.default ?? '';
}

function optionPairs(field, lists) {
  if (typeof field.options === 'function') return field.options(lists);
  if (Array.isArray(field.options)) return field.options;
  const rows = lists[field.options.list] || [];
  return rows.map((r) => [String(r[field.options.value] ?? ''), String(r[field.options.label] ?? '')]);
}

const truthy = (v) => ['on', 'Y', 'y', '1', 'true', true, 1].includes(v);

/** Legacy pages stored editor HTML with \\uXXXX escapes at some point; undo that for display. */
export function decodeUnicodeEscapes(s) {
  return String(s ?? '').replace(/\\u([0-9a-fA-F]{4})/g, (_, h) => String.fromCharCode(parseInt(h, 16)));
}

function control(field, record, lists, isNew, idPrefix = 'f-') {
  const id = `${idPrefix}${field.name}`;
  const v = valueOf(field, record);
  const ro = field.readonly === true || (field.readonly === 'edit' && !isNew);
  const req = field.required ? 'required' : '';
  switch (field.type) {
    case 'static':
      return `<div class="static">${esc(v === '' ? '-' : v)}</div>`;
    case 'textarea':
      return `<textarea id="${id}" class="input textarea" name="${field.name}" rows="${field.rows || 4}" ${req} ${ro ? 'readonly' : ''}>${esc(v)}</textarea>`;
    case 'richtext':
      return `<div class="richtext" data-field="${field.name}" data-default-height="${field.height || 260}"><div class="richtext__toolbar"></div><div class="richtext__editor" style="height:${field.height || 260}px"></div>
              <textarea name="${field.name}" hidden>${esc(decodeUnicodeEscapes(v))}</textarea></div>`;
    case 'multitext': {
      const items = (typeof field.items === 'function' ? field.items(record || {}, lists) : []).filter((x) => x !== null && x !== undefined);
      const rows = (items.length ? items : ['']).map((val) => `<div class="row multitext__row">
          <input class="input" type="text" name="${field.name}" value="${esc(val)}" placeholder="${esc(field.placeholder || '')}">
          <button class="btn btn-neutral" type="button" data-remove title="삭제">−</button></div>`).join('');
      return `<div class="multitext stack" data-field="${field.name}" ${field.count ? `data-count="${field.count}"` : ''}>${rows}
              <div><button class="btn btn-neutral" type="button" data-add>+ 추가</button></div></div>`;
    }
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
      return `<div class="stack">${now}<input id="${id}" type="file" name="${field.name}" ${field.accept ? `accept="${field.accept}"` : ''} ${req}></div>`;
    }
    default: {
      const type = ['number', 'date', 'password', 'time'].includes(field.type) ? field.type : 'text';
      return `<input id="${id}" class="input" type="${type}" name="${field.name}" value="${esc(v)}" ${req} ${ro ? 'readonly' : ''}
                     placeholder="${esc(field.placeholder || '')}" ${field.maxlength ? `maxlength="${field.maxlength}"` : ''}>`;
    }
  }
}

/** Fields that need the full work-area width; everything else flows into as many columns as fit. */
function isWideField(field) {
  if (field.wide !== undefined) return field.wide;
  return field.type === 'richtext' || field.type === 'multitext' || (field.type === 'textarea' && (field.rows || 4) > 6);
}

function fieldMarkup(field, record, lists, isNew) {
  return `<label class="student-detail__field" for="f-${field.name}">
    <span>${esc(field.label)}${field.required ? ' <b class="req">*</b>' : ''}</span>
    ${control(field, record, lists, isNew)}
    ${field.help ? `<small class="hint">${esc(field.help)}</small>` : ''}
  </label>`;
}

function studentDetailMarkup({ cfg, fields, record, lists, grids, isNew, listHash, extras, canDelete }) {
  const byName = new Map(fields.map((field) => [field.name, field]));
  const sections = (cfg.sections || []).map((section) => ({
    ...section,
    fields: section.fields.map((name) => byName.get(name)).filter(Boolean),
  }));
  return `<div class="student-detail">
    <form class="card form-grid student-detail__profile" novalidate>
      <div class="student-detail__profile-head">
        <div><h2>개인 정보</h2><p>수강생의 기본 정보, 연락처 및 학적 정보를 수정합니다.</p></div>
      </div>
      <div class="student-detail__sections">
        ${sections.map((section) => `<section class="student-detail__section" aria-label="${esc(section.title)}">
          <h3>${esc(section.title)}</h3>
          <div class="student-detail__section-body">${section.fields.map((field) => fieldMarkup(field, record, lists, isNew)).join('')}</div>
        </section>`).join('')}
      </div>
      <p class="form-error" role="alert"></p>
      <div class="form-actions student-detail__actions">
        <a class="btn btn-neutral" href="${listHash}">목록</a>
        ${!isNew && cfg.remove ? `<button class="btn btn-danger" type="button" data-act="delete" ${canDelete ? '' : `disabled title="${esc(cfg.remove.blocked || '삭제할 수 없습니다.')}"`}>삭제</button>` : ''}
        ${cfg.readOnly ? '' : `<button class="btn btn-primary" type="submit">${esc(cfg.saveLabel || '저장')}</button>`}
      </div>
    </form>
    <section class="card student-detail__history" aria-label="마이페이지 상세">
      <div class="student-detail__history-head">
        <div><h2>마이페이지 상세</h2><p>학원 학습·출결·숙제·구매 및 온라인 학습 기록을 확인합니다.</p></div>
        <div class="student-detail__tabs" role="tablist" aria-label="마이페이지 상세 항목">
          ${grids.map((grid, index) => `<button type="button" role="tab" id="student-tab-${index}" aria-controls="student-panel-${index}" aria-selected="${index === 0}" class="${index === 0 ? 'active' : ''}" data-student-tab="${index}">${esc(grid.title)}</button>`).join('')}
        </div>
      </div>
      <div class="student-detail__panels">
        ${grids.map((grid, index) => `<div class="student-detail__panel${grid.html ? ' student-detail__panel--rich' : ''}" id="student-panel-${index}" role="tabpanel" aria-labelledby="student-tab-${index}" ${index ? 'hidden' : ''}>${grid.html || `<div id="grid-${index}"></div>`}</div>`).join('')}
      </div>
    </section>
  </div>`;
}

/** wangEditor (vendored) for richtext fields; images upload to the BE's /image3. */
function mountEditors(form) {
  const editors = [];
  const lib = window.wangEditor;
  form.querySelectorAll('.richtext').forEach((box) => {
    const textarea = box.querySelector('textarea');
    if (!lib) { textarea.hidden = false; textarea.className = 'input textarea'; textarea.rows = 10; return; }
    const editor = lib.createEditor({
      selector: box.querySelector('.richtext__editor'),
      html: textarea.value || '<p></p>',
      mode: 'default',
      config: {
        placeholder: '내용을 입력하세요',
        MENU_CONF: {
          uploadImage: { server: '/image3', fieldName: 'file', maxFileSize: 10 * 1024 * 1024, headers: { Authorization: `Bearer ${auth.token}` } },
        },
        onChange: (ed) => { textarea.value = ed.getHtml(); },
      },
    });
    lib.createToolbar({ editor, selector: box.querySelector('.richtext__toolbar'), mode: 'default',
      config: { excludeKeys: ['group-video', 'fullScreen'] } });
    editors.push(editor);
  });
  return editors;
}

export function renderLegacyForm(cfg, options = {}) {
  return async (view, id, query = {}) => {
    const modal = Boolean(options.modal);
    const idPrefix = modal ? 'modal-f-' : 'f-';
    const isNew = id === 'new';
    const read = isNew ? cfg.create : cfg.read;
    const data = read ? await api.get(`/api/screens/${read.screen}`, read.params ? read.params(id, query) : {}) : { objects: {}, lists: {} };
    const record = isNew ? null : data.objects?.[cfg.object];
    if (!isNew && (!record || Object.keys(record).length === 0)) throw new Error(`${cfg.title} 정보를 찾을 수 없습니다.`);
    const lists = data.lists || {};
    const listHash = typeof cfg.list === 'function' ? cfg.list(query) : cfg.list;
    const canDelete = !isNew && cfg.remove && (!cfg.remove.when || cfg.remove.when(record, data));

    const fields = cfg.fields.filter((f) => !(f.only === 'edit' && isNew) && !(f.only === 'new' && !isNew));
    const extras = (cfg.extra || []).filter((a) => !(a.only === 'edit' && isNew))
      .map((a, i) => `<button class="btn ${a.primary ? 'btn-primary' : 'btn-neutral'}" type="button" data-extra="${i}">${esc(a.label)}</button>`).join('');
    const grids = isNew ? [] : (typeof cfg.grids === 'function' ? cfg.grids(data) : (cfg.grids || []));
    const note = typeof cfg.note === 'function' ? cfg.note(record || {}, data) : cfg.note;
    const isStudentDetail = cfg.layout === 'student-detail' && !isNew;

    view.innerHTML = `
      <div class="page-head">
        <div><h1>${esc(cfg.title)} ${isNew ? '등록' : (cfg.readOnly ? '' : '상세')}</h1>${note ? `<p>${esc(note)}</p>` : ''}</div>
        ${extras ? `<div class="toolbar" style="margin:0">${extras}</div>` : ''}
      </div>
      ${isStudentDetail ? studentDetailMarkup({ cfg, fields, record, lists, grids, isNew, listHash, extras, canDelete }) : `<div class="fit-scroll">
      <form class="card form-grid form-grid--cols" novalidate>
        ${fields.map((f) => `
          <div class="form-field${isWideField(f) ? ' form-field--wide' : ''}">
            <label for="${idPrefix}${f.name}">${esc(f.label)}${f.required ? ' <span class="req">*</span>' : ''}</label>
            <div>${control(f, record, lists, isNew, idPrefix)}${f.help ? `<p class="hint">${esc(f.help)}</p>` : ''}</div>
          </div>`).join('')}
        <p class="form-error" role="alert"></p>
        <div class="form-actions">
          ${modal ? '<button class="btn btn-neutral" type="button" data-modal-close>닫기</button>' : `<a class="btn btn-neutral" href="${listHash}">목록</a>`}
          ${!isNew && cfg.remove ? `<button class="btn btn-danger" type="button" data-act="delete" ${canDelete ? '' : `disabled title="${esc(cfg.remove.blocked || '삭제할 수 없습니다.')}"`}>삭제</button>` : ''}
          ${cfg.readOnly ? '' : `<button class="btn btn-primary" type="submit">${esc(cfg.saveLabel || '저장')}</button>`}
        </div>
      </form>
      ${grids.map((g, i) => `<div class="card"><h2>${esc(g.title)}</h2><div id="grid-${i}"></div></div>`).join('')}
      </div>`}`;

    const form = view.querySelector('form');
    if (form.querySelector('.richtext')) form.classList.add('form-grid--richtext');
    const error = form.querySelector('.form-error');
    const editors = mountEditors(form);

    // multitext: add / remove rows
    form.querySelectorAll('.multitext').forEach((box) => {
      box.addEventListener('click', (e) => {
        if (e.target.closest('[data-add]')) {
          const row = box.querySelector('.multitext__row').cloneNode(true);
          row.querySelector('input').value = '';
          box.querySelector('[data-add]').parentElement.before(row);
          row.querySelector('input').focus();
        } else if (e.target.closest('[data-remove]')) {
          const rows = box.querySelectorAll('.multitext__row');
          if (rows.length > 1) e.target.closest('.multitext__row').remove();
          else rows[0].querySelector('input').value = '';
        }
      });
    });

    // Long forms scroll inside this box (never the page): size it to the viewport bottom.
    const scroller = modal ? null : view.querySelector('.fit-scroll');
    const richtextBoxes = [...form.querySelectorAll('.richtext')];

    // A rich-text toolbar can make an otherwise compact form overflow by a few pixels on FHD.
    // Keep the action row visible and give the editor (which already has its own scrollbar) only
    // the vertical space that remains in the work area.
    function fitRichtextEditors() {
      if (!scroller || !richtextBoxes.length) return;
      richtextBoxes.forEach((box) => {
        box.querySelector('.richtext__editor').style.height = `${box.dataset.defaultHeight}px`;
      });
      const px = (e, prop) => parseFloat(getComputedStyle(e)[prop]) || 0;
      const content = scroller.closest('.content');
      const available = window.innerHeight - scroller.getBoundingClientRect().top - px(content, 'paddingBottom');
      const richHeight = richtextBoxes.reduce((sum, box) => sum + box.offsetHeight, 0);
      const fixedHeight = form.offsetHeight - richHeight;
      const boxBudget = Math.floor((available - fixedHeight - 2) / richtextBoxes.length);
      richtextBoxes.forEach((box) => {
        const editor = box.querySelector('.richtext__editor');
        const toolbarHeight = box.querySelector('.richtext__toolbar').offsetHeight;
        const preferred = Number(box.dataset.defaultHeight) || 260;
        editor.style.height = `${Math.max(140, Math.min(preferred, boxBudget - toolbarHeight - 2))}px`;
      });
    }
    function fitScroller() {
      const px = (e, prop) => parseFloat(getComputedStyle(e)[prop]) || 0;
      const content = scroller.closest('.content');
      const top = scroller.getBoundingClientRect().top + window.scrollY;
      scroller.style.maxHeight = `${Math.max(240, window.innerHeight - top - px(content, 'paddingBottom'))}px`;
      fitRichtextEditors();
    }
    if (scroller) {
      window.addEventListener('resize', fitScroller);
      fitScroller();
    }
    if (isStudentDetail) view.closest('.content')?.classList.add('student-detail-content');

    const gridApis = grids.map((g, i) => {
      if (!g.columns) return null;
      const grid = createDataGrid(view.querySelector(`#grid-${i}`), { columnDefs: g.columns, gridOptions: { domLayout: isStudentDetail ? 'normal' : 'autoHeight' } });
      grid.setData(lists[g.list] || []);
      return grid;
    });

    if (isStudentDetail) {
      view.querySelectorAll('[data-student-tab]').forEach((tab) => tab.addEventListener('click', () => {
        const selected = Number(tab.dataset.studentTab);
        view.querySelectorAll('[data-student-tab]').forEach((button, index) => {
          const active = index === selected;
          button.classList.toggle('active', active);
          button.setAttribute('aria-selected', String(active));
          view.querySelector(`#student-panel-${index}`).hidden = !active;
        });
        requestAnimationFrame(() => gridApis[selected]?.refit());
      }));
      requestAnimationFrame(() => gridApis[0]?.refit());
    }

    view.querySelectorAll('[data-extra]').forEach((b) => b.addEventListener('click', async () => {
      const a = cfg.extra[Number(b.dataset.extra)];
      if (a.route) {
        const route = typeof a.route === 'function' ? a.route(record, query) : a.route;
        if (options.onRoute) options.onRoute(route, record, query);
        else window.location.hash = `#${route}`;
        return;
      }
      if (a.prompt) {
        const values = await openFormModal({ title: a.prompt.title || a.label, fields: a.prompt.fields, submitLabel: a.prompt.submitLabel || '저장' });
        if (!values) return;
        try {
          const fd = new FormData();
          Object.entries(a.payload(record || {}, values, query)).forEach(([k, v]) => fd.set(k, v ?? ''));
          await api.postLegacy(a.url, fd);
          error.textContent = '';
          alert(a.success || '처리되었습니다.');
        } catch (err) {
          error.textContent = err.message;
        }
        return;
      }
      api.openLegacy(typeof a.legacy === 'function' ? a.legacy(record, query) : a.legacy);
    }));

    function payload() {
      const fd = new FormData(form);
      // values the legacy form carried in hidden inputs (record keys, parent ids …)
      Object.entries(cfg.hidden ? cfg.hidden(record || {}, query, isNew, data) : {}).forEach(([k, v]) => fd.set(k, v ?? ''));
      // disabled selects are not submitted by the browser; keep their values
      form.querySelectorAll('select[disabled]').forEach((s) => fd.set(s.name, s.value));
      // checkbox mirrors: legacy JS copied the checkbox state into a hidden field before submitting
      form.querySelectorAll('input[type="checkbox"][data-mirror]').forEach((c) => fd.set(c.dataset.mirror, c.checked ? c.dataset.on : c.dataset.off));
      // multitext: drop empty rows, publish the count (legacy anscnt-style hidden field)
      form.querySelectorAll('.multitext').forEach((box) => {
        const name = box.dataset.field;
        const values = [...box.querySelectorAll(`input[name="${name}"]`)].map((i) => i.value.trim()).filter(Boolean);
        fd.delete(name);
        values.forEach((v) => fd.append(name, v));
        if (box.dataset.count) fd.set(box.dataset.count, String(values.length));
      });
      if (cfg.beforeSubmit) cfg.beforeSubmit(fd, form, record || {}, data);
      return fd;
    }

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      error.textContent = '';
      const missing = fields.find((f) => f.required && f.type !== 'file' && !String(form.elements[f.name]?.value ?? '').trim());
      if (missing) { error.textContent = `${missing.label}을(를) 입력하세요.`; form.elements[missing.name]?.focus?.(); return; }
      const missingFile = fields.find((f) => f.required && f.type === 'file' && !form.elements[f.name]?.files?.length);
      if (missingFile) { error.textContent = `${missingFile.label} 파일을 선택하세요.`; return; }
      const submit = form.querySelector('button[type="submit"]');
      submit.disabled = true;
      try {
        const res = await api.postLegacy(isNew && cfg.saveNew ? cfg.saveNew : cfg.save, payload());
        if (cfg.afterSave) { await cfg.afterSave(res, view, query); return; }
        if (modal) options.onDone?.();
        else window.location.hash = typeof cfg.after === 'function' ? cfg.after(query, record) : listHash;
      } catch (err) {
        error.textContent = err.message;
      } finally {
        submit.disabled = false;
      }
    });

    form.querySelector('[data-act="delete"]')?.addEventListener('click', async () => {
      if (!await confirmModal('삭제 확인', cfg.remove.confirm || '삭제하시겠습니까?')) return;
      try {
        const url = typeof cfg.remove.url === 'function' ? cfg.remove.url(record, query) : cfg.remove.url;
        await api.postLegacy(url, payload());
        if (modal) options.onDone?.();
        else window.location.hash = listHash;
      } catch (err) {
        error.textContent = err.message.replace('저장하지', '삭제하지');
      }
    });

    view.querySelector('[data-modal-close]')?.addEventListener('click', () => options.onClose?.());

    return () => {
      if (scroller) window.removeEventListener('resize', fitScroller);
      if (isStudentDetail) view.closest('.content')?.classList.remove('student-detail-content');
      gridApis.forEach((g) => g.destroy());
      editors.forEach((ed) => { try { ed.destroy(); } catch { /* already gone */ } });
    };
  };
}
