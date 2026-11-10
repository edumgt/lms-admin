// Small modal form: openFormModal({ title, fields, submitLabel }) -> Promise<values | null>
import { esc } from './dom.js';

function control(f) {
  const id = `m-${f.name}`;
  const req = f.required ? 'required' : '';
  if (f.type === 'textarea') return `<textarea id="${id}" class="input textarea" name="${f.name}" rows="${f.rows || 3}" ${req}>${esc(f.value ?? '')}</textarea>`;
  if (f.type === 'select') {
    return `<select id="${id}" class="select" name="${f.name}" ${req}>${(f.options || []).map(([v, l]) =>
      `<option value="${esc(v)}" ${String(f.value ?? '') === String(v) ? 'selected' : ''}>${esc(l)}</option>`).join('')}</select>`;
  }
  if (f.type === 'static') return `<div class="static">${esc(f.value ?? '-')}</div>`;
  const type = ['number', 'password', 'date', 'time'].includes(f.type) ? f.type : 'text';
  return `<input id="${id}" class="input" type="${type}" name="${f.name}" value="${esc(f.value ?? '')}" ${req} placeholder="${esc(f.placeholder || '')}" autocomplete="off">`;
}

export function openFormModal({ title, fields = [], submitLabel = '저장', danger = false, message = '' }) {
  return new Promise((resolve) => {
    const wrap = document.createElement('div');
    wrap.className = 'app-modal';
    wrap.innerHTML = `
      <div class="app-modal__backdrop"></div>
      <form class="app-modal__panel" role="dialog" aria-modal="true" novalidate>
        <h2>${esc(title)}</h2>
        ${message ? `<p class="app-modal__msg">${esc(message)}</p>` : ''}
        <div class="form-grid app-modal__grid">
          ${fields.map((f) => `<label for="m-${f.name}">${esc(f.label)}${f.required ? ' <span class="req">*</span>' : ''}</label><div>${control(f)}</div>`).join('')}
        </div>
        <p class="form-error" role="alert"></p>
        <div class="app-modal__actions">
          <button class="btn btn-neutral" type="button" data-cancel>취소</button>
          <button class="btn ${danger ? 'btn-danger' : 'btn-primary'}" type="submit">${esc(submitLabel)}</button>
        </div>
      </form>`;
    document.body.append(wrap);
    const form = wrap.querySelector('form');
    const error = form.querySelector('.form-error');
    const close = (value) => { document.removeEventListener('keydown', onKey); wrap.remove(); resolve(value); };
    const onKey = (e) => { if (e.key === 'Escape') close(null); };
    document.addEventListener('keydown', onKey);
    wrap.querySelector('.app-modal__backdrop').addEventListener('click', () => close(null));
    form.querySelector('[data-cancel]').addEventListener('click', () => close(null));
    form.addEventListener('submit', (e) => {
      e.preventDefault();
      const missing = fields.find((f) => f.required && !String(form.elements[f.name]?.value ?? '').trim());
      if (missing) { error.textContent = `${missing.label}을(를) 입력하세요.`; form.elements[missing.name].focus(); return; }
      close(Object.fromEntries(new FormData(form).entries()));
    });
    (form.querySelector('input:not([type=hidden]), select, textarea') || form.querySelector('button[type=submit]')).focus();
  });
}

/** Confirm dialog in the same style. */
export function confirmModal(title, message, { danger = true, submitLabel = '확인' } = {}) {
  return openFormModal({ title, message, fields: [], submitLabel, danger }).then((v) => v !== null);
}

/** Read-only record view used by management lists; editing is an explicit secondary action. */
export function openRecordModal({ title, subtitle = '', fields = [], onEdit } = {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="${esc(title || '상세 정보')}">
      <header class="record-modal__head"><div><h2>${esc(title || '상세 정보')}</h2>${subtitle ? `<p>${esc(subtitle)}</p>` : ''}</div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body"><dl class="record-modal__fields">${fields.map((field) => `<dt>${esc(field.label)}</dt><dd title="${esc(field.value == null || field.value === '' ? '-' : String(field.value))}">${esc(field.value == null || field.value === '' ? '-' : String(field.value))}</dd>`).join('')}</dl></div>
      <footer class="record-modal__actions"><button type="button" class="btn btn-neutral" data-close>닫기</button>${onEdit ? '<button type="button" class="btn btn-primary" data-edit>상세 편집</button>' : ''}</footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (event) => { if (event.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (event) => {
    if (event.target.closest('[data-close]')) close();
    if (event.target.closest('[data-edit]')) { close(); onEdit(); }
  });
  wrap.querySelector('.record-modal__close').focus();
}
