// 접수 관리 (요구사항 2-3, HX-005 전반부). Route: #/intakes
// 목록(상태 칩 + 종류 + 기간 + 검색) → 행 클릭 → 상세 모달(이력 타임라인 · 상태 전이 · 예약일시 · 담당 배정 · 학생 전환 · 내용 수정)
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { ATTEMPT_STATUS, pill, shareLink } from './levelTests.js';
import { studentIdentityHtml, studentIdentityText } from '../studentIdentity.js';

export const STATUS = {
  RECEIVED: { label: '접수', pill: 'pill-received' },
  CONTACTED: { label: '연락완료', pill: 'pill-contacted' },
  RESERVED: { label: '예약확정', pill: 'pill-reserved' },
  DONE: { label: '완료', pill: 'pill-done' },
  CANCELLED: { label: '취소', pill: 'pill-cancelled' },
};
const KIND = { CONSULT: '상담', LEVEL_TEST: '레벨테스트' };
const GRADES = ['초5', '초6', '중1', '중2', '중3', '예비고1', '고1', '기타'];

const statusPill = (s) => `<span class="pill ${STATUS[s]?.pill || ''}">${esc(STATUS[s]?.label || s || '-')}</span>`;
const kst = (v) => (v ? fmt.datetime(String(v).replace('T', ' ')) : '-');
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));
/** "2026-11-13 15:00:00" → datetime-local 값 "2026-11-13T15:00" */
const toLocalInput = (v) => (v ? String(v).replace(' ', 'T').slice(0, 16) : '');

export function renderIntakes(view) {
  const state = { page: 1, status: '', kind: '', q: '', from: '', to: '' };

  view.innerHTML = `
    <div class="page-head">
      <div><h1>접수 관리</h1><p>웹·전화로 들어온 상담 및 레벨테스트 신청을 처리합니다. 행을 클릭하면 이력 확인과 상태 변경, 학생 전환을 할 수 있습니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="상태 필터"></div>
        <select class="select" name="kind" aria-label="종류">
          <option value="">종류 전체</option>
          ${Object.entries(KIND).map(([v, l]) => `<option value="${v}">${l}</option>`).join('')}
        </select>
        <input class="input" type="date" name="from" aria-label="접수일 시작">
        <span class="intake-toolbar__tilde">~</span>
        <input class="input" type="date" name="to" aria-label="접수일 끝">
        <input class="input grow" name="q" placeholder="학생 이름 · 보호자 이름 · 연락처" aria-label="검색어">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
        <button class="btn btn-neutral" type="button" data-act="new">전화·방문 접수 등록</button>
      </form>
      <div id="grid"></div>
    </div>`;

  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');

  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '접수일시', field: 'createdAt', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '종류', field: 'kind', minWidth: 100, valueFormatter: (p) => KIND[p.value] || p.value },
      { headerName: '학생 · 온라인 아이디', field: 'studentName', minWidth: 210, cellClass: 'cell-link', cellRenderer: (p) => studentIdentityHtml(p.value, p.data.onlineId), valueFormatter: (p) => studentIdentityText(p.value, p.data.onlineId) },
      { headerName: '학년', field: 'studentGrade', minWidth: 80, valueFormatter: (p) => dash(p.value) },
      { headerName: '학교', field: 'studentSchool', minWidth: 120, valueFormatter: (p) => dash(p.value) },
      { headerName: '보호자', field: 'guardianName', minWidth: 100, valueFormatter: (p) => dash(p.value) },
      { headerName: '연락처', field: 'guardianPhone', minWidth: 130 },
      { headerName: '희망일정', field: 'preferredAt', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '예약일시', field: 'reservedAt', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '상태', field: 'status', minWidth: 110, cellRenderer: (p) => statusPill(p.value) },
      { headerName: '담당', field: 'assignedTo', minWidth: 100, valueFormatter: (p) => dash(p.value) },
      { headerName: '학생', field: 'studentSn', minWidth: 90, valueFormatter: (p) => (p.value ? `#${p.value}` : '-') },
    ],
    onRowClicked: (row) => openIntakeModal(row.sn, refresh),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => {
      state.page = Math.floor(((state.page - 1) * state.size) / size) + 1;
      state.size = size;
      load();
    },
  });
  state.size = grid.pageSize;

  function renderChips(byStatus = {}) {
    const total = Object.values(byStatus).reduce((a, b) => a + Number(b || 0), 0);
    const items = [['', '전체', total], ...Object.entries(STATUS).map(([k, v]) => [k, v.label, byStatus[k] ?? 0])];
    chips.innerHTML = items.map(([value, label, count]) =>
      `<button type="button" class="chip ${state.status === value ? 'active' : ''}" data-status="${value}" aria-pressed="${state.status === value}">${esc(label)} <b>${fmt.number(count)}</b></button>`).join('');
  }
  renderChips();
  chips.addEventListener('click', (e) => {
    const b = e.target.closest('[data-status]');
    if (!b) return;
    state.status = b.dataset.status;
    state.page = 1;
    chips.querySelectorAll('.chip').forEach((c) => { const on = c === b; c.classList.toggle('active', on); c.setAttribute('aria-pressed', String(on)); });
    load();
  });

  form.addEventListener('submit', (e) => {
    e.preventDefault();
    Object.assign(state, { page: 1, kind: form.kind.value, from: form.from.value, to: form.to.value, q: form.q.value.trim() });
    load();
  });
  form.addEventListener('reset', () => setTimeout(() => { state.status = ''; form.requestSubmit(); }, 0));

  async function loadStats() {
    try {
      const s = await api.get('/api/intakes/stats');
      renderChips(s.byStatus);
      kpis.innerHTML = `<span class="intake-kpi"><small>오늘 접수</small><b>${fmt.number(s.today)}</b></span>`
        + `<span class="intake-kpi ${s.overdue > 0 ? 'is-warn' : ''}"><small>24시간 미처리</small><b>${fmt.number(s.overdue)}</b></span>`
        + `<span class="intake-kpi"><small>전체</small><b>${fmt.number(s.total)}</b></span>`;
    } catch (err) {
      kpis.innerHTML = `<span class="intake-kpi is-warn"><small>${esc(err.message)}</small></span>`;
    }
  }

  async function load() {
    grid.loading();
    try {
      const data = await api.get('/api/intakes', state);
      grid.setData(data.items, data);
    } catch (err) {
      grid.showMessage(err.status === 403 ? '접수 관리는 상담실장·대표 역할만 볼 수 있습니다.' : err.message);
    }
  }
  function refresh() { load(); loadStats(); }

  // 전화·방문으로 받은 접수를 바로 등록 (공개 폼을 거치지 않는 건). 등록 후 상세를 열어 예약·학생 전환으로 이어 간다.
  form.querySelector('[data-act="new"]').addEventListener('click', async () => {
    const v = await openFormModal({
      title: '전화·방문 접수 등록', message: '이미 통화하거나 방문 상담한 건이므로 "연락완료" 상태로 등록되고 담당자는 본인으로 지정됩니다.',
      fields: [
        { name: 'source', label: '접수 경로', type: 'select', options: [['PHONE', '전화'], ['VISIT', '방문']] },
        { name: 'kind', label: '종류', type: 'select', options: Object.entries(KIND) },
        { name: 'studentName', label: '학생 이름', required: true },
        { name: 'studentGrade', label: '학년', type: 'select', options: [['', '선택 안 함'], ...GRADES.map((g) => [g, g])] },
        { name: 'studentSchool', label: '학교' },
        { name: 'guardianName', label: '보호자 이름' },
        { name: 'guardianPhone', label: '보호자 연락처', required: true, placeholder: '숫자만 (예: 01012345678)' },
        { name: 'preferredDate', label: '희망 상담일', type: 'date' },
        { name: 'preferredTime', label: '희망 시각', type: 'time' },
        { name: 'message', label: '상담 메모', type: 'textarea', rows: 3 },
      ], submitLabel: '등록',
    });
    if (!v) return;
    try {
      const { preferredDate, preferredTime, ...rest } = v;
      const created = await api.post('/api/intakes', { ...rest, preferredAt: preferredDate ? `${preferredDate}T${preferredTime || '00:00'}` : null });
      state.page = 1;
      refresh();
      window.dispatchEvent(new Event('lms:consultations-changed'));
      openIntakeModal(created.sn, refresh);
    } catch (err) { await confirmModal('등록 실패', err.message, { submitLabel: '확인' }); }
  });

  refresh();
  return () => grid.destroy();
}

// ---------------------------------------------------------------------------
// 상세 모달

let assigneesCache = null;
async function assignees() {
  if (!assigneesCache) {
    try { assigneesCache = await api.get('/api/intakes/assignees'); } catch { assigneesCache = []; }
  }
  return assigneesCache;
}

function stepper(status) {
  const chain = ['RECEIVED', 'CONTACTED', 'RESERVED', 'DONE'];
  if (status === 'CANCELLED') return `<div class="intake-steps is-cancelled">${statusPill('CANCELLED')}<span>취소된 접수입니다.</span></div>`;
  const idx = chain.indexOf(status);
  return `<ol class="intake-steps">${chain.map((s, i) => `<li class="${i < idx ? 'done' : i === idx ? 'current' : ''}"><span>${i + 1}</span>${STATUS[s].label}</li>`).join('')}</ol>`;
}

function timeline(logs) {
  if (!logs?.length) return '<p class="hint">이력이 없습니다.</p>';
  return `<ol class="intake-timeline">${[...logs].reverse().map((l) => `<li>
    <time>${esc(kst(l.createdAt))}</time>
    <div><strong>${l.fromStatus && l.fromStatus !== l.toStatus ? `${esc(STATUS[l.fromStatus]?.label || l.fromStatus)} → ` : ''}${esc(STATUS[l.toStatus]?.label || l.toStatus)}</strong>
    ${l.note ? `<p>${esc(l.note)}</p>` : ''}<small>${esc(l.actor || '-')}</small></div></li>`).join('')}</ol>`;
}

export async function openIntakeModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="접수 상세">
      <header class="record-modal__head"><div><h2>접수 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body intake-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><button type="button" class="btn btn-neutral" data-close>닫기</button></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  wrap.querySelector('.record-modal__close').focus();

  const body = wrap.querySelector('.intake-modal__body');
  const head = wrap.querySelector('.record-modal__head p');
  const error = wrap.querySelector('.form-error');
  let changed = false;
  const staff = await assignees();

  async function run(fn) {
    error.textContent = '';
    try {
      const d = await fn();
      changed = true;
      onChange();
      window.dispatchEvent(new Event('lms:consultations-changed'));
      render(d);
    } catch (err) {
      error.textContent = err.message;
    }
  }

  function render(d) {
    const next = d.nextStatus;
    const terminal = !next;
    head.textContent = `${KIND[d.kind] || d.kind} · ${studentIdentityText(d.studentName, d.onlineId)} · ${kst(d.createdAt)} 접수 (${d.source})`;
    const fields = [
      ['학생', studentIdentityText(d.studentName, d.onlineId)], ['학년', dash(d.studentGrade)], ['학교', dash(d.studentSchool)],
      ['보호자', dash(d.guardianName)], ['연락처', d.guardianPhone], ['개인정보 동의', d.privacyConsent === 'Y' ? '동의' : '미동의'],
      ['희망 일정 1', kst(d.preferredAt)], ['희망 일정 2', kst(d.preferredAt2)], ['예약 일시', kst(d.reservedAt)],
      ['담당', dash(d.assignedTo)], ['전환된 학생', d.studentSn ? `#${d.studentSn}${d.student ? ` · ${studentIdentityText(d.student.name, d.student.onlineId)} (${d.student.status})` : ''}` : '-'], ['최근 수정', kst(d.updatedAt)],
    ];
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>접수 정보</h3>
        <dl class="record-modal__fields intake-modal__fields">${fields.map(([k, v]) => `<dt>${esc(k)}</dt><dd title="${esc(v)}">${esc(v)}</dd>`).join('')}</dl>
        <h3>문의 내용 · 메모</h3>
        <p class="intake-modal__message">${d.message ? esc(d.message) : '<span class="hint">내용 없음</span>'}</p>
        <div class="intake-modal__row">
          <button type="button" class="btn btn-neutral" data-act="edit">내용 수정</button>
          <button type="button" class="btn btn-neutral" data-act="convert" ${d.studentSn || d.status === 'CANCELLED' ? 'disabled' : ''} title="${d.studentSn ? '이미 전환되었습니다.' : '보호자(연락처 기준 재사용)와 학생 레코드를 만들고 이 접수에 연결합니다.'}">학생으로 전환</button>
          <button type="button" class="btn btn-primary" data-act="level-test" ${!d.studentSn || d.status === 'CANCELLED' ? 'disabled' : ''} title="${d.studentSn ? '학생에게 보낼 레벨테스트 응시 링크를 만듭니다 (열린 링크가 있으면 재사용).' : '먼저 학생으로 전환해야 합니다.'}">레벨테스트 링크 발급</button>
        </div>
        <h3>레벨테스트 <small>${(d.attempts || []).length}건</small></h3>
        ${(d.attempts || []).length ? `<div class="intake-timeline intake-modal__attempts"><table class="score-table"><thead><tr><th>발급</th><th>시험</th><th>상태</th><th>점수</th><th>관리</th></tr></thead><tbody>${d.attempts.map((a) => `<tr><td data-label="발급">${esc(kst(a.createdAt))}</td><td data-label="시험" title="${esc(a.testTitle)}">${esc(a.testTitle)}</td><td data-label="상태">${pill(ATTEMPT_STATUS, a.status)}</td><td data-label="점수">${a.totalScore === null || a.totalScore === undefined ? '-' : `${a.totalScore} / ${a.maxScore}`}</td><td data-label="관리" class="intake-modal__row intake-modal__attempt-actions" style="margin:0;flex-wrap:nowrap"><button type="button" class="btn btn-neutral" data-copy="${esc(a.accessToken)}">링크</button><a class="btn btn-neutral" href="#/level-tests?sn=${a.sn}">응시</a>${a.diagnosisSn ? `<a class="btn btn-neutral" href="#/diagnoses?sn=${a.diagnosisSn}">진단서</a>` : ''}</td></tr>`).join('')}</tbody></table></div>` : '<p class="hint">발급된 레벨테스트가 없습니다.</p>'}
      </section>
      <section class="intake-modal__col">
        <h3>처리 상태</h3>
        ${stepper(d.status)}
        ${terminal ? '' : `
        <form class="intake-modal__action" data-form="status">
          ${next === 'RESERVED' || d.status === 'RESERVED' ? `<label>예약 일시 <span class="req">*</span><input class="input" type="datetime-local" name="reservedAt" value="${esc(toLocalInput(d.reservedAt))}" step="600"></label>` : ''}
          <label>처리 메모<input class="input" name="note" maxlength="500" placeholder="통화 내용, 안내 사항 등"></label>
          <div class="intake-modal__row">
            <button type="submit" class="btn btn-primary">${esc(STATUS[next].label)}(으)로 변경</button>
            <button type="button" class="btn btn-danger" data-act="cancel">접수 취소</button>
          </div>
        </form>`}
        <h3>담당 배정</h3>
        <form class="intake-modal__action intake-modal__row" data-form="assign">
          <select class="select" name="assignedTo" aria-label="담당자">
            <option value="">담당 없음</option>
            ${staff.map((s) => `<option value="${esc(s.userid)}" ${s.userid === d.assignedTo ? 'selected' : ''}>${esc(s.username || s.userid)} (${esc(s.userid)} · ${s.role === 'OWNER' ? '대표' : '상담실장'})</option>`).join('')}
          </select>
          <button type="submit" class="btn btn-neutral">배정</button>
        </form>
        <h3>처리 이력 <small>${d.logs?.length || 0}건</small></h3>
        ${timeline(d.logs)}
      </section>`;

    body.querySelector('[data-form="status"]')?.addEventListener('submit', (e) => {
      e.preventDefault();
      const f = e.currentTarget;
      const payload = { status: next, note: f.note.value.trim() || null, reservedAt: f.reservedAt?.value || null };
      if (next === 'RESERVED' && !payload.reservedAt && !d.reservedAt) { error.textContent = '예약 일시를 입력하세요.'; f.reservedAt.focus(); return; }
      run(() => api.patch(`/api/intakes/${sn}/status`, payload));
    });
    body.querySelector('[data-act="cancel"]')?.addEventListener('click', async () => {
      const v = await openFormModal({ title: '접수 취소', message: '취소 사유를 남기면 이력에 기록됩니다. 취소된 접수는 되돌릴 수 없습니다.', fields: [{ name: 'note', label: '사유', type: 'textarea' }], submitLabel: '접수 취소', danger: true });
      if (v === null) return;
      run(() => api.patch(`/api/intakes/${sn}/status`, { status: 'CANCELLED', note: v.note || null }));
    });
    body.querySelector('[data-form="assign"]').addEventListener('submit', (e) => {
      e.preventDefault();
      run(() => api.patch(`/api/intakes/${sn}/assign`, { assignedTo: e.currentTarget.assignedTo.value || null }));
    });
    body.querySelector('[data-act="edit"]').addEventListener('click', async () => {
      const v = await openFormModal({
        title: '접수 내용 수정',
        fields: [
          { name: 'studentGrade', label: '학년', type: 'select', value: d.studentGrade || '', options: [['', '선택'], ...GRADES.map((g) => [g, g])] },
          { name: 'studentSchool', label: '학교', value: d.studentSchool || '' },
          { name: 'guardianName', label: '보호자 이름', value: d.guardianName || '' },
          { name: 'preferredAt', label: '희망 일정 1', type: 'text', value: toLocalInput(d.preferredAt), placeholder: 'YYYY-MM-DDTHH:mm' },
          { name: 'preferredAt2', label: '희망 일정 2', type: 'text', value: toLocalInput(d.preferredAt2), placeholder: 'YYYY-MM-DDTHH:mm' },
          { name: 'message', label: '문의 내용 · 메모', type: 'textarea', rows: 5, value: d.message || '' },
        ],
      });
      if (v === null) return;
      run(() => api.put(`/api/intakes/${sn}`, v));
    });
    body.querySelector('[data-act="level-test"]').addEventListener('click', async () => {
      if (!await confirmModal('레벨테스트 링크 발급', `${d.studentName} 학생의 응시 링크를 발급합니다. 보호자 연락처로 알림톡(현재 Mock) 발송 이력이 남습니다.`, { danger: false, submitLabel: '발급' })) return;
      error.textContent = '';
      try {
        const a = await api.post(`/api/intakes/${sn}/level-test`, {});
        changed = true; onChange();
        render(await api.get(`/api/intakes/${sn}`));
        await shareLink(a.url, a.reused ? '기존 응시 링크 (재사용)' : '응시 링크');
      } catch (err) { error.textContent = err.message; }
    });
    body.querySelectorAll('[data-copy]').forEach((b) => b.addEventListener('click', () => shareLink(d.attempts.find((a) => a.accessToken === b.dataset.copy)?.url || b.dataset.copy)));
    body.querySelectorAll('.intake-timeline a.btn').forEach((a) => a.addEventListener('click', close));
    body.querySelector('[data-act="convert"]').addEventListener('click', async () => {
      if (!await confirmModal('학생으로 전환', `${d.studentName} 학생과 보호자(${d.guardianPhone}) 레코드를 만들고 이 접수에 연결합니다. 같은 연락처의 보호자가 있으면 재사용합니다.`, { danger: false, submitLabel: '전환' })) return;
      run(() => api.post(`/api/intakes/${sn}/convert`, {}));
    });
  }

  try {
    render(await api.get(`/api/intakes/${sn}`));
  } catch (err) {
    body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`;
  }
  return () => changed;
}
