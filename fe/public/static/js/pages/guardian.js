// 보호자 등록/수정 (replaces etcgo/detail.jsp). Route: #/guardians/new, #/guardians/{sn}
import { api } from '../api.js';
import { esc } from '../dom.js';
import { confirmModal } from '../modal.js';

const POSTCODE_SRC = 'https://t1.daumcdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js'; // same as the legacy screen

function loadPostcode() {
  if (window.daum?.Postcode) return Promise.resolve();
  return new Promise((resolve, reject) => {
    const s = document.createElement('script');
    s.src = POSTCODE_SRC;
    s.onload = resolve;
    s.onerror = () => reject(new Error('주소 검색 서비스를 불러오지 못했습니다.'));
    document.head.append(s);
  });
}

export async function renderGuardianForm(view, id) {
  const isNew = id === 'new';
  const listHash = '#/s/etcgoList';
  let g = { elsname: '', phone: '', zipcode: '', elsjiaddr: '', elsroaddr: '', studentCount: 0, deletable: false };
  if (!isNew) g = await api.get(`/api/guardians/${encodeURIComponent(id)}`);

  view.innerHTML = `
    <div class="page-head">
      <div><h1>${isNew ? '보호자 등록' : '보호자 상세'}</h1><p>보호자 전화번호로 학생과 연결됩니다.</p></div>
    </div>
    <form class="card form-grid" novalidate>
      <label for="g-name">보호자 명 <span class="req">*</span></label>
      <input id="g-name" class="input" name="elsname" value="${esc(g.elsname)}" required maxlength="50">

      <label for="g-phone">연락처 ${isNew ? '<span class="req">*</span>' : ''}</label>
      <div><input id="g-phone" class="input" name="phone" value="${esc(g.phone)}" inputmode="numeric" ${isNew ? 'required' : 'readonly'}
                  placeholder="숫자만 입력">${isNew ? '' : '<p class="hint">학생 연결 기준이라 변경할 수 없습니다.</p>'}</div>

      <label for="g-zip">주소</label>
      <div class="stack">
        <div class="row">
          <input id="g-zip" class="input" name="zipcode" value="${esc(g.zipcode)}" placeholder="우편번호" style="width:120px" readonly>
          <button class="btn btn-neutral" type="button" data-act="postcode">주소찾기</button>
        </div>
        <input class="input" name="elsroaddr" value="${esc(g.elsroaddr)}" placeholder="도로명 주소" aria-label="도로명 주소">
        <input class="input" name="elsjiaddr" value="${esc(g.elsjiaddr)}" placeholder="지번 주소 / 상세 주소" aria-label="지번 주소">
      </div>

      ${isNew ? '' : `<label>대상인원</label><div class="static">${esc(g.studentCount)}명</div>`}

      <p class="form-error" role="alert"></p>
      <div class="form-actions">
        <a class="btn btn-neutral" href="${listHash}">목록</a>
        ${isNew ? '' : `<button class="btn btn-danger" type="button" data-act="delete" ${g.deletable ? '' : 'disabled title="소속 회원이 있거나 B2C 기본 보호자라 삭제할 수 없습니다."'}>삭제</button>`}
        <button class="btn btn-primary" type="submit">저장</button>
      </div>
    </form>`;

  const form = view.querySelector('form');
  const error = form.querySelector('.form-error');

  form.querySelector('[data-act="postcode"]').addEventListener('click', async () => {
    try {
      await loadPostcode();
      new window.daum.Postcode({
        oncomplete: (d) => {
          form.zipcode.value = d.zonecode;
          form.elsroaddr.value = d.roadAddress;
          form.elsjiaddr.value = d.jibunAddress || d.autoJibunAddress || '';
          form.elsjiaddr.focus();
        },
      }).open();
    } catch (err) {
      error.textContent = err.message;
    }
  });

  form.querySelector('[data-act="delete"]')?.addEventListener('click', async () => {
    if (!await confirmModal('보호자 삭제', '보호자 정보를 삭제하시겠습니까?')) return;
    try {
      await api.del(`/api/guardians/${encodeURIComponent(id)}`);
      window.location.hash = listHash;
    } catch (err) {
      error.textContent = err.message;
    }
  });

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    error.textContent = '';
    const body = Object.fromEntries(new FormData(form).entries());
    if (!body.elsname?.trim()) { error.textContent = '보호자 명을 입력하세요.'; form.elsname.focus(); return; }
    const submit = form.querySelector('button[type="submit"]');
    submit.disabled = true;
    try {
      if (isNew) await api.post('/api/guardians', body);
      else await api.put(`/api/guardians/${encodeURIComponent(id)}`, body);
      window.location.hash = listHash;
    } catch (err) {
      error.textContent = err.message;
    } finally {
      submit.disabled = false;
    }
  });
}
