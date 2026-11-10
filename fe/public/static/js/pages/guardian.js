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

function validateForm(form, isNew) {
  const errors = [];
  if (!form.elsname.value.trim()) {
    errors.push('보호자 명은 필수 입력입니다.');
  }
  const phoneVal = form.phone.value.trim();
  if (isNew) {
    if (!/^\d{9,11}$/.test(phoneVal)) {
      errors.push('연락처 형식이 올바르지 않습니다.');
    }
  }
  return errors;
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
    <form class="card form-grid grid-cols-1 md:grid-cols-2 gap-3 p-4 rounded-lg border border-gray-300 dark:border-gray-700" novalidate>
      <label for="g-name" class="block text-sm font-semibold uppercase text-gray-500 dark:text-gray-400 mb-1">보호자 명 <span class="req">*</span></label>
      <input id="g-name" class="input h-8 rounded-md border border-gray-300 dark:border-gray-700 focus-visible:ring-2 focus-visible:ring-blue-500 w-full" name="elsname" value="${esc(g.elsname)}" required maxlength="50" aria-required="true" aria-invalid="false">

      <label for="g-phone" class="block text-sm font-semibold uppercase text-gray-500 dark:text-gray-400 mb-1">연락처 ${isNew ? '<span class="req">*</span>' : ''}</label>
      <div>
        <input id="g-phone" class="input h-8 rounded-md border border-gray-300 dark:border-gray-700 focus-visible:ring-2 focus-visible:ring-blue-500 w-full" name="phone" value="${esc(g.phone)}" inputmode="numeric" ${isNew ? 'required aria-required="true"' : 'readonly aria-readonly="true"'} placeholder="숫자만 입력" aria-invalid="false">
        ${isNew ? '' : '<p class="hint text-gray-500 dark:text-gray-400 text-xs mt-1">학생 연결 기준이라 변경할 수 없습니다.</p>'}
      </div>

      <label for="g-zip" class="block text-sm font-semibold uppercase text-gray-500 dark:text-gray-400 mb-1">주소</label>
      <div class="stack">
        <div class="row flex gap-3 mb-2">
          <input id="g-zip" class="input h-8 rounded-md border border-gray-300 dark:border-gray-700 focus-visible:ring-2 focus-visible:ring-blue-500 w-30" name="zipcode" value="${esc(g.zipcode)}" placeholder="우편번호" readonly aria-readonly="true">
          <button class="btn btn-neutral h-8 px-3" type="button" data-act="postcode" aria-label="주소찾기">주소찾기</button>
        </div>
        <input class="input h-8 rounded-md border border-gray-300 dark:border-gray-700 focus-visible:ring-2 focus-visible:ring-blue-500 w-full mb-2" name="elsroaddr" value="${esc(g.elsroaddr)}" placeholder="도로명 주소" aria-label="도로명 주소">
        <input class="input h-8 rounded-md border border-gray-300 dark:border-gray-700 focus-visible:ring-2 focus-visible:ring-blue-500 w-full" name="elsjiaddr" value="${esc(g.elsjiaddr)}" placeholder="지번 주소 / 상세 주소" aria-label="지번 주소">
      </div>

      ${isNew ? '' : `<label class="block text-sm font-semibold uppercase text-gray-500 dark:text-gray-400 mb-1">대상인원</label><div class="static">${esc(g.studentCount)}명</div>`}

      <p class="form-error text-red-600 dark:text-red-400 text-sm mt-2" role="alert" aria-live="assertive"></p>
      <div class="form-actions flex gap-3 mt-4 col-span-full">
        <a class="btn btn-neutral h-8 px-4" href="${listHash}" aria-label="목록">목록</a>
        ${isNew ? '' : `<button class="btn btn-danger h-8 px-4" type="button" data-act="delete" ${g.deletable ? '' : 'disabled title="소속 회원이 있거나 B2C 기본 보호자라 삭제할 수 없습니다."'} aria-disabled="${!g.deletable}">삭제</button>`}
        <button class="btn btn-primary h-8 px-4" type="submit" aria-label="저장">저장</button>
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
      error.textContent = err.message || '삭제 중 오류가 발생했습니다.';
    }
  });

  form.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    error.textContent = '';
    const errors = validateForm(form, isNew);
    if (errors.length > 0) {
      error.textContent = errors.join(' ');
      form.querySelectorAll('input').forEach(input => {
        if (errors.some(e => e.includes(input.name === 'elsname' ? '보호자 명' : '연락처'))) {
          input.setAttribute('aria-invalid', 'true');
        } else {
          input.setAttribute('aria-invalid', 'false');
        }
      });
      return;
    }
    const data = {
      elsname: form.elsname.value.trim(),
      phone: form.phone.value.trim(),
      zipcode: form.zipcode.value.trim(),
      elsjiaddr: form.elsjiaddr.value.trim(),
      elsroaddr: form.elsroaddr.value.trim(),
    };
    try {
      if (isNew) {
        await api.post('/api/guardians', data);
      } else {
        await api.put(`/api/guardians/${encodeURIComponent(id)}`, data);
      }
      await confirmModal('저장되었습니다.', '', { okOnly: true });
      window.location.hash = listHash;
    } catch (err) {
      error.textContent = err.message || '저장 중 오류가 발생했습니다.';
    }
  });
}

// 커리큘럼 안내 게시용 공통 웹 템플릿
export function renderCurriculumGuide(view) {
  view.innerHTML = `
    <div class="page-head">
      <div><h1>커리큘럼 안내</h1><p>중등 영어학원 입학 및 레벨테스트 관련 커리큘럼 안내입니다.</p></div>
    </div>
    <div class="card p-4 rounded-lg border border-gray-300 dark:border-gray-700">
      <h2 class="text-lg font-semibold mb-3">입학 레벨테스트 안내</h2>
      <p class="mb-2">- 레벨테스트는 학생의 현재 영어 실력을 평가하여 적절한 학습 레벨을 배정하기 위한 절차입니다.</p>
      <p class="mb-2">- 테스트 결과에 따라 맞춤형 학습 계획이 제공됩니다.</p>
      <h2 class="text-lg font-semibold mt-4 mb-3">상담 신청 안내</h2>
      <p class="mb-2">- 상담 신청은 보호자 정보를 기반으로 진행됩니다.</p>
      <p class="mb-2">- 상담 시 학습 목표 및 학생 상태를 상세히 안내해 드립니다.</p>
    </div>`;
}
