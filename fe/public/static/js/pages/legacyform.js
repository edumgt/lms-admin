// Config-driven detail/form screen.
// Read: GET /api/screens/{readScreen} (legacy controller -> JSON objects/lists).
// Save/delete: multipart POST to the legacy *Save / *Delete endpoint, so its persistence and file-upload
// logic is reused unchanged. Configs live in ../forms.js.
import { api, auth } from '../api.js';
import { el, esc } from '../dom.js';

function valueOf(field, record) {
  const key = field.source || field.name;
  return record?.[key] ?? field.default ?? '';
}

function optionPairs(field, lists) {
  if (Array.isArray(field.options)) return field.options;
  const rows = lists[field.options.list] || [];
  return rows.map((r) => [String(r[field.options.value] ?? ''), String(r[field.options.label] ?? '')]);
}

function control(field, record, lists, isNew) {
  const id = `f-${field.name}`;
  const v = valueOf(field, record);
  const ro = field.readonly === true || (field.readonly === 'edit' && !isNew);
  const req = field.required ? 'required' : '';
  switch (field.type) {
    case 'textarea':
      return `<textarea id="${id}" class="input textarea" name="${field.name}" rows="${field.rows || 4}" ${req} ${ro ? 'readonly' : ''}>${esc(v)}</textarea>`;
    case 'select': {
      const opts = optionPairs(field, lists).map(([val, label]) =>
        `<option value="${esc(val)}" ${String(v) === String(val) ? 'selected' : ''}>${esc(label)}</option>`).join('');
      const blank = field.placeholder ? `<option value="">${esc(field.placeholder)}</option>` : '';
      return `<select id="${id}" class="select" name="${field.name}" ${req} ${ro ? 'disabled' : ''}>${blank}${opts}</select>`;
    }
    case 'file': {
      const current = field.preview ? field.preview(record || {}) : null;
      const isImg = current && /\.(png|jpe?g|gif|webp|bmp)$/i.test(current);
      const now = current
        ? (isImg ? `<a href="${esc(current)}" target="_blank" rel="noopener"><img class="file-preview" src="${esc(current)}" alt=""></a>`
          : `<a href="${esc(current)}" target="_blank" rel="noopener">${esc(current.split('/').pop())}</a>`)
        : '<span class="hint">등록된 파일 없음</span>';
      return `<div class="stack">${now}<input id="${id}" type="file" name="${field.name}" ${field.accept ? `accept="${field.accept}"` : ''}></div>`;
    }
    default:
      return `<input id="${id}" class="input" type="${field.type === 'number' ? 'number' : 'text'}" name="${field.name}"
                     value="${esc(v)}" ${req} ${ro ? 'readonly' : ''} placeholder="${esc(field.placeholder || '')}">`;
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

export function renderLegacyForm(cfg) {
  return async (view, id, query = {}) => {
    const isNew = id === 'new';
    const read = isNew ? cfg.create : cfg.read;
    const data = await api.get(`/api/screens/${read.screen}`, read.params ? read.params(id, query) : {});
    const record = isNew ? null : data.objects?.[cfg.object];
    if (!isNew && (!record || Object.keys(record).length === 0)) throw new Error(`${cfg.title} 정보를 찾을 수 없습니다.`);
    const lists = data.lists || {};
    const listHash = typeof cfg.list === 'function' ? cfg.list(query) : cfg.list;

    const fields = cfg.fields.filter((f) => !(f.only === 'edit' && isNew) && !(f.only === 'new' && !isNew));
    view.innerHTML = `
      <div class="page-head">
        <div><h1>${esc(cfg.title)} ${isNew ? '등록' : '상세'}</h1>${cfg.note ? `<p>${esc(cfg.note)}</p>` : ''}</div>
      </div>
      <form class="card form-grid" novalidate>
        ${fields.map((f) => `
          <label for="f-${f.name}">${esc(f.label)}${f.required ? ' <span class="req">*</span>' : ''}</label>
          <div>${control(f, record, lists, isNew)}${f.help ? `<p class="hint">${esc(f.help)}</p>` : ''}</div>`).join('')}
        <p class="form-error" role="alert"></p>
        <div class="form-actions">
          <a class="btn btn-neutral" href="${listHash}">목록</a>
          ${!isNew && cfg.remove ? '<button class="btn btn-danger" type="button" data-act="delete">삭제</button>' : ''}
          <button class="btn btn-primary" type="submit">저장</button>
        </div>
      </form>`;

    const form = view.querySelector('form');
    const error = form.querySelector('.form-error');

    function payload() {
      const fd = new FormData(form);
      // values the legacy form carried in hidden inputs (record keys, parent ids …)
      Object.entries(cfg.hidden ? cfg.hidden(record || {}, query, isNew) : {}).forEach(([k, v]) => fd.set(k, v ?? ''));
      // disabled selects are not submitted by the browser; keep their values
      form.querySelectorAll('select[disabled]').forEach((s) => fd.set(s.name, s.value));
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
        await postLegacy(isNew && cfg.saveNew ? cfg.saveNew : cfg.save, payload());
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
        const url = typeof cfg.remove.url === 'function' ? cfg.remove.url(record, query) : cfg.remove.url;
        await postLegacy(url, payload());
        window.location.hash = listHash;
      } catch (err) {
        error.textContent = err.message.replace('저장하지', '삭제하지');
      }
    });
  };
}

export { el };
