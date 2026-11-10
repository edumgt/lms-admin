// 관리자 등록/수정 (replaces usert/detailStaff.jsp, staffForm.jsp). Route: #/staff/new, #/staff/{userid}
import { api, auth } from '../api.js';
import { esc } from '../dom.js';
import { confirmModal } from '../modal.js';

export async function renderStaffForm(view, id) {
  const isNew = id === 'new';
  const listHash = '#/s/staffList';
  const [{ roles }, s] = await Promise.all([
    api.get('/api/staff/options'),
    isNew ? Promise.resolve({ userid: '', username: '', usertypecode: '', mobile: '' }) : api.get(`/api/staff/${encodeURIComponent(id)}`),
  ]);
  const canEdit = auth.user?.usertype === 'SA';
  const self = !isNew && s.userid === auth.user?.userid;

  view.innerHTML = `
    <div class="page-head">
      <div><h1>${isNew ? '관리자 등록' : '관리자 상세'}</h1>
      <p>${canEdit ? '관리자 계정 변경은 슈퍼관리자(SA)만 할 수 있습니다.' : '조회만 가능합니다. 변경은 슈퍼관리자(SA)에게 요청하세요.'}</p></div>
    </div>
    <form class="card form-grid" novalidate>
      <label for="s-id">아이디 ${isNew ? '<span class="req">*</span>' : ''}</label>
      <input id="s-id" class="input" name="userid" value="${esc(s.userid)}" ${isNew ? 'required' : 'readonly'} autocomplete="off">
      <label for="s-name">이름 <span class="req">*</span></label>
      <input id="s-name" class="input" name="username" value="${esc(s.username)}" required>
      <label for="s-role">분류(권한) <span class="req">*</span></label>
      <select id="s-role" class="select" name="usertypecode" required>
        <option value="">::선택::</option>
        ${roles.map((r) => `<option value="${esc(r.value)}" ${r.value === s.usertypecode ? 'selected' : ''}>${esc(r.label)}</option>`).join('')}
      </select>
      <label for="s-mobile">연락처</label>
      <input id="s-mobile" class="input" name="mobile" value="${esc(s.mobile)}" inputmode="numeric">
      <label for="s-pw">${isNew ? '비밀번호 <span class="req">*</span>' : '새 비밀번호'}</label>
      <div><input id="s-pw" class="input" type="password" name="password" autocomplete="new-password" ${isNew ? 'required' : ''}
                  placeholder="${isNew ? '8자 이상' : '변경할 때만 입력 (8자 이상)'}"></div>
      <p class="form-error" role="alert"></p>
      <div class="form-actions">
        <a class="btn btn-neutral" href="${listHash}">목록</a>
        ${!isNew && canEdit ? `<button class="btn btn-danger" type="button" data-act="delete" ${self ? 'disabled title="본인 계정은 삭제할 수 없습니다."' : ''}>삭제</button>` : ''}
        ${canEdit ? '<button class="btn btn-primary" type="submit">저장</button>' : ''}
      </div>
    </form>`;

  const form = view.querySelector('form');
  const error = form.querySelector('.form-error');
  if (!canEdit) form.querySelectorAll('input, select').forEach((e) => { e.disabled = true; });

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    error.textContent = '';
    const body = Object.fromEntries(new FormData(form).entries());
    try {
      if (isNew) await api.post('/api/staff', body);
      else await api.put(`/api/staff/${encodeURIComponent(id)}`, body);
      window.location.hash = listHash;
    } catch (err) {
      error.textContent = err.message;
    }
  });
  form.querySelector('[data-act="delete"]')?.addEventListener('click', async () => {
    if (!await confirmModal('관리자 계정 삭제', '관리자 계정을 삭제하시겠습니까?')) return;
    try {
      await api.del(`/api/staff/${encodeURIComponent(id)}`);
      window.location.hash = listHash;
    } catch (err) {
      error.textContent = err.message;
    }
  });
}
