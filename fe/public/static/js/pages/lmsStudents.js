// LMS 학생 관리 (4단계). Route: #/lms-students[?sn=]
// 학생(lms_student)·보호자 정보, 반 이동, 레거시 학습 계정 연결, 접수·응시·진단·반 이력, 상담 기록.
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { ATTEMPT_STATUS, kst, myRole, pill } from './levelTests.js';
import { studentIdentityHtml, studentIdentityText } from '../studentIdentity.js';

export const STUDENT_STATUS = {
  PROSPECT: { label: '상담', pill: 'pill-received' },
  TESTED: { label: '응시', pill: 'pill-contacted' },
  ENROLLED: { label: '재원', pill: 'pill-done' },
  LEAVE: { label: '휴원', pill: 'pill-reserved' },
  WITHDRAWN: { label: '퇴원', pill: 'pill-cancelled' },
};
const DIAG = { DRAFT: { label: '초안', pill: 'pill-reserved' }, CONFIRMED: { label: '확정', pill: 'pill-done' } };
const GRADES = ['초5', '초6', '중1', '중2', '중3', '예비고1', '고1', '기타'];
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));

export function renderLmsStudents(view, query = {}) {
  const state = { page: 1, status: '', levelCode: '', classSn: '', q: '' };
  view.innerHTML = `
    <div class="page-head">
      <div><h1>학생 관리 (LMS)</h1><p>접수에서 전환되거나 직접 등록한 학생입니다. 레거시 수강생(회원) 계정은 학생 상세에서 연결합니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="상태 필터"></div>
        <select class="select" name="levelCode" aria-label="레벨"><option value="">레벨 전체</option><option>A</option><option>B</option><option>C</option></select>
        <select class="select" name="classSn" aria-label="반"><option value="">반 전체</option><option value="0">반 없음</option></select>
        <input class="input grow" name="q" placeholder="이름 · 연락처 · 학교 · 계정" aria-label="검색어">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
        <button class="btn btn-neutral" type="button" data-act="new">학생 등록</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');
  api.get('/api/classes').then((cs) => { form.classSn.innerHTML += cs.map((c) => `<option value="${c.sn}">${esc(c.name)}${c.status !== 'ACTIVE' ? ' (종료)' : ''}</option>`).join(''); }).catch(() => {});
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '이름 · 온라인 아이디', field: 'name', minWidth: 210, cellClass: 'cell-link', cellRenderer: (p) => studentIdentityHtml(p.value, p.data.onlineId), valueFormatter: (p) => studentIdentityText(p.value, p.data.onlineId) },
      { headerName: '학년', field: 'grade', minWidth: 80, valueFormatter: (p) => dash(p.value) },
      { headerName: '학교', field: 'school', minWidth: 120, valueFormatter: (p) => dash(p.value) },
      { headerName: '상태', field: 'status', minWidth: 90, cellRenderer: (p) => pill(STUDENT_STATUS, p.value) },
      { headerName: '레벨', field: 'levelCode', minWidth: 70, valueFormatter: (p) => dash(p.value) },
      { headerName: '반', field: 'className', minWidth: 140, valueFormatter: (p) => dash(p.value) },
      { headerName: '보호자', field: 'guardianName', minWidth: 100, valueFormatter: (p) => dash(p.value) },
      { headerName: '보호자 연락처', field: 'guardianPhone', minWidth: 130, valueFormatter: (p) => dash(p.value) },
      { headerName: '레벨테스트', field: 'lastAttemptStatus', minWidth: 100, valueFormatter: (p) => ATTEMPT_STATUS[p.value]?.label || dash(p.value) },
      { headerName: '진단서', field: 'lastDiagnosisStatus', minWidth: 80, valueFormatter: (p) => DIAG[p.value]?.label || dash(p.value) },
      { headerName: '학습 계정', field: 'userid', minWidth: 120, valueFormatter: (p) => (p.data.onlineId ? `${p.data.onlineId}${p.data.accountName ? ` (${p.data.accountName})` : ''}` : '미연결') },
      { headerName: '등록일', field: 'createdAt', minWidth: 110, valueFormatter: (p) => fmt.date(p.value) },
    ],
    onRowClicked: (row) => openStudentModal(row.sn, refresh),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => { state.page = Math.floor(((state.page - 1) * state.size) / size) + 1; state.size = size; load(); },
  });
  state.size = grid.pageSize;
  function renderChips(by = {}) {
    const total = Object.values(by).reduce((a, b) => a + Number(b || 0), 0);
    const items = [['', '전체', total], ...Object.entries(STUDENT_STATUS).map(([k, v]) => [k, v.label, by[k] ?? 0])];
    chips.innerHTML = items.map(([value, label, count]) => `<button type="button" class="chip ${state.status === value ? 'active' : ''}" data-status="${value}" aria-pressed="${state.status === value}">${esc(label)} <b>${fmt.number(count)}</b></button>`).join('');
  }
  renderChips();
  chips.addEventListener('click', (e) => {
    const b = e.target.closest('[data-status]');
    if (!b) return;
    state.status = b.dataset.status; state.page = 1;
    chips.querySelectorAll('.chip').forEach((c) => { const on = c === b; c.classList.toggle('active', on); c.setAttribute('aria-pressed', String(on)); });
    load();
  });
  form.addEventListener('submit', (e) => { e.preventDefault(); Object.assign(state, { page: 1, levelCode: form.levelCode.value, classSn: form.classSn.value, q: form.q.value.trim() }); load(); });
  form.addEventListener('reset', () => setTimeout(() => { state.status = ''; form.requestSubmit(); }, 0));
  form.querySelector('[data-act="new"]').addEventListener('click', async () => {
    const v = await openFormModal({
      title: '학생 직접 등록 (전화·방문)',
      message: '접수 관리에도 전화/방문 접수(연락완료)로 함께 남습니다. 보호자는 연락처가 같으면 기존 정보를 재사용합니다.',
      fields: [
        { name: 'name', label: '학생 이름', required: true },
        { name: 'grade', label: '학년', type: 'select', options: [['', '선택'], ...GRADES.map((g) => [g, g])] },
        { name: 'school', label: '학교' },
        { name: 'phone', label: '학생 연락처', placeholder: '선택' },
        { name: 'guardianName', label: '보호자 이름' },
        { name: 'guardianPhone', label: '보호자 연락처', required: true, placeholder: '숫자만' },
        { name: 'source', label: '경로', type: 'select', value: 'PHONE', options: [['PHONE', '전화'], ['VISIT', '방문']] },
        { name: 'status', label: '상태', type: 'select', value: 'PROSPECT', options: Object.entries(STUDENT_STATUS).map(([k, v]) => [k, v.label]) },
        { name: 'memo', label: '메모', type: 'textarea' },
      ],
      submitLabel: '등록',
    });
    if (!v) return;
    try { const d = await api.post('/api/lms-students', v); refresh(); openStudentModal(d.sn, refresh); }
    catch (err) { await confirmModal('등록 실패', err.message, { submitLabel: '확인' }); }
  });
  async function loadStats() {
    try {
      const s = await api.get('/api/lms-students/stats');
      renderChips(s.byStatus);
      kpis.innerHTML = `<span class="intake-kpi"><small>재원</small><b>${fmt.number(s.byStatus.ENROLLED)}</b></span>`
        + `<span class="intake-kpi ${s.enrolledNoClass > 0 ? 'is-warn' : ''}"><small>재원 · 반 없음</small><b>${fmt.number(s.enrolledNoClass)}</b></span>`
        + `<span class="intake-kpi ${s.noAccount > 0 ? 'is-warn' : ''}"><small>재원 · 계정 미연결</small><b>${fmt.number(s.noAccount)}</b></span>`
        + `<span class="intake-kpi"><small>전체</small><b>${fmt.number(s.total)}</b></span>`;
    } catch (err) { kpis.innerHTML = `<span class="intake-kpi is-warn"><small>${esc(err.message)}</small></span>`; }
  }
  async function load() {
    grid.loading();
    try { const data = await api.get('/api/lms-students', state); grid.setData(data.items, data); }
    catch (err) { grid.showMessage(err.message); }
  }
  function refresh() { load(); loadStats(); }
  refresh();
  if (query.sn) openStudentModal(Number(query.sn), refresh);
  return () => grid.destroy();
}

export async function openStudentModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="학생 상세">
      <header class="record-modal__head"><div><h2>학생 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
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
  const role = await myRole();
  const canEdit = role === 'OWNER' || role === 'COUNSELOR';
  let classes = [];
  try { classes = await api.get('/api/classes'); } catch { /* 강사는 자기 반만 */ }

  async function run(fn) {
    error.textContent = '';
    try { render(await fn()); onChange(); } catch (err) { error.textContent = err.message; }
  }
  function render(d) {
    head.textContent = `${studentIdentityText(d.name, d.onlineId)} · ${STUDENT_STATUS[d.status]?.label || d.status}${d.levelCode ? ` · 레벨 ${d.levelCode}` : ''}${d.className ? ` · ${d.className}` : ''}`;
    const att = d.attendance || {};
    const fields = [['이름', studentIdentityText(d.name, d.onlineId)], ['학년 / 학교', `${dash(d.grade)} / ${dash(d.school)}`], ['학생 연락처', dash(d.phone)], ['상태', STUDENT_STATUS[d.status]?.label || d.status],
      ['레벨 / 반', `${dash(d.levelCode)} / ${dash(d.className)}`], ['등록 / 입회', `${fmt.date(d.createdAt)} / ${dash(d.enrolledAt)}`],
      ['보호자', `${dash(d.guardianName)}${d.guardianRelation ? ` (${d.guardianRelation})` : ''}`], ['보호자 연락처', `${dash(d.guardianPhone)}${d.alimtalkOptin === 'N' ? ' · 알림톡 거부' : ''}`],
      ['학습 계정', d.onlineId ? `${d.onlineId}${d.accountName ? ` (${d.accountName})` : ''}` : '미연결'],
      ['출결 누계', `출석 ${att.PRESENT || 0} · 지각 ${att.LATE || 0} · 결석 ${att.ABSENT || 0} · 공결 ${att.EXCUSED || 0}`]];
    const active = classes.filter((c) => c.status === 'ACTIVE');
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>기본 정보</h3>
        <dl class="record-modal__fields intake-modal__fields">${fields.map(([k, v]) => `<dt>${esc(k)}</dt><dd title="${esc(v)}">${esc(v)}</dd>`).join('')}</dl>
        <p class="intake-modal__message">${d.memo ? esc(d.memo) : '<span class="hint">메모 없음</span>'}</p>
        ${canEdit ? `<div class="intake-modal__row">
          <button type="button" class="btn btn-neutral" data-act="edit">학생 정보 수정</button>
          <button type="button" class="btn btn-neutral" data-act="guardian">보호자 수정</button>
          <button type="button" class="btn btn-neutral" data-act="account">${d.userid ? '계정 변경' : '학습 계정 연결'}</button>
        </div>
        <h3>반 이동</h3>
        <form class="intake-modal__action intake-modal__row" data-form="class">
          <select class="select" name="classSn" aria-label="반"><option value="">반 없음</option>${active.map((c) => `<option value="${c.sn}" ${c.sn === d.classSn ? 'selected' : ''}>${esc(c.name)} · 레벨 ${esc(c.levelCode || '-')} · ${c.members}${c.capacity ? `/${c.capacity}` : ''}명</option>`).join('')}</select>
          <button type="submit" class="btn btn-neutral">이동</button>
        </form>` : ''}
        <h3>상담 기록 <small>${(d.counselNotes || []).length}건</small></h3>
        <form class="intake-modal__action" data-form="note">
          <div class="intake-modal__row" style="margin:0"><select class="select" name="channel" style="min-width:110px"><option value="PHONE">전화</option><option value="VISIT">방문</option><option value="KAKAO">카카오</option></select><input class="input" name="note" maxlength="4000" placeholder="상담 내용" style="flex:1;min-width:0" required><button type="submit" class="btn btn-neutral">기록</button></div>
        </form>
        ${(d.counselNotes || []).length ? `<ol class="intake-timeline" style="max-height:160px">${d.counselNotes.map((n) => `<li><time>${esc(kst(n.counselAt))}</time><div><strong>${esc(n.channel || '-')}</strong><p>${esc(n.note)}</p><small>${esc(n.actor || '-')}</small></div></li>`).join('')}</ol>` : ''}
      </section>
      <section class="intake-modal__col">
        <h3>레벨테스트 <small>${(d.attempts || []).length}건</small></h3>
        ${(d.attempts || []).length ? `<div class="intake-timeline"><table class="score-table"><thead><tr><th>발급</th><th>시험</th><th>상태</th><th>점수</th><th></th></tr></thead><tbody>${d.attempts.map((a) => `<tr><td>${esc(fmt.date(a.createdAt))}</td><td title="${esc(a.testTitle)}">${esc(a.testTitle)}</td><td>${pill(ATTEMPT_STATUS, a.status)}</td><td>${a.totalScore === null || a.totalScore === undefined ? '-' : `${a.totalScore} / ${a.maxScore}`}</td><td><a class="btn btn-neutral" href="#/level-tests?sn=${a.sn}">응시</a>${a.diagnosisSn ? ` <a class="btn btn-neutral" href="#/diagnoses?sn=${a.diagnosisSn}">진단서</a>` : ''}</td></tr>`).join('')}</tbody></table></div>` : '<p class="hint">없음</p>'}
        <h3>진단서 <small>${(d.diagnoses || []).length}건</small></h3>
        ${(d.diagnoses || []).length ? `<div class="intake-timeline"><table class="score-table"><thead><tr><th>생성</th><th>레벨</th><th>상태</th><th>확정 반</th><th>확정</th></tr></thead><tbody>${d.diagnoses.map((x) => `<tr><td>${esc(fmt.date(x.createdAt))}</td><td>${esc(dash(x.recommendLevel))}</td><td>${pill(DIAG, x.status)}</td><td>${esc(dash(x.confirmedClassName))}</td><td>${x.confirmedAt ? `${esc(fmt.date(x.confirmedAt))} · ${esc(x.confirmedBy)}` : '-'}</td></tr>`).join('')}</tbody></table></div>` : '<p class="hint">없음</p>'}
        <h3>반 이력 <small>${(d.classHistory || []).length}건</small></h3>
        ${(d.classHistory || []).length ? `<div class="intake-timeline"><table class="score-table"><thead><tr><th>반</th><th>레벨</th><th>시작</th><th>종료</th></tr></thead><tbody>${d.classHistory.map((h) => `<tr><td>${esc(h.className)}</td><td>${esc(dash(h.levelCode))}</td><td>${esc(h.joinedAt)}</td><td>${esc(h.leftAt || '현재')}</td></tr>`).join('')}</tbody></table></div>` : '<p class="hint">없음</p>'}
        <h3>접수 <small>${(d.intakes || []).length}건</small></h3>
        ${(d.intakes || []).length ? `<div class="intake-timeline"><table class="score-table"><thead><tr><th>접수</th><th>종류</th><th>경로</th><th>상태</th><th>담당</th></tr></thead><tbody>${d.intakes.map((i) => `<tr><td>${esc(kst(i.createdAt))}</td><td>${i.kind === 'CONSULT' ? '상담' : '레벨테스트'}</td><td>${esc(i.source)}</td><td>${esc(i.status)}</td><td>${esc(dash(i.assignedTo))}</td></tr>`).join('')}</tbody></table></div>` : '<p class="hint">없음</p>'}
      </section>`;
    body.querySelectorAll('a.btn').forEach((a) => a.addEventListener('click', close));
    body.querySelector('[data-form="note"]').addEventListener('submit', (e) => { e.preventDefault(); const f = e.currentTarget; run(() => api.post(`/api/lms-students/${sn}/counsel-notes`, { channel: f.channel.value, note: f.note.value.trim() })); });
    body.querySelector('[data-form="class"]')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const v = e.currentTarget.classSn.value;
      const target = v ? active.find((c) => String(c.sn) === v) : null;
      if (!await confirmModal('반 이동', target ? `${d.name} 학생을 ${target.name} 반으로 이동합니다. 이전 반은 오늘 날짜로 종료됩니다.` : `${d.name} 학생의 반 배정을 해제합니다.`, { danger: !target, submitLabel: '이동' })) return;
      run(() => api.put(`/api/lms-students/${sn}/class`, { classSn: v ? Number(v) : null }));
    });
    body.querySelector('[data-act="edit"]')?.addEventListener('click', async () => {
      const v = await openFormModal({ title: '학생 정보 수정', fields: [
        { name: 'name', label: '이름', required: true, value: d.name },
        { name: 'grade', label: '학년', type: 'select', value: d.grade || '', options: [['', '선택'], ...GRADES.map((g) => [g, g])] },
        { name: 'school', label: '학교', value: d.school || '' },
        { name: 'phone', label: '학생 연락처', value: d.phone || '' },
        { name: 'status', label: '상태', type: 'select', value: d.status, options: Object.entries(STUDENT_STATUS).map(([k, x]) => [k, x.label]) },
        { name: 'levelCode', label: '레벨', value: d.levelCode || '' },
        { name: 'memo', label: '메모', type: 'textarea', rows: 4, value: d.memo || '' },
      ] });
      if (!v) return;
      run(() => api.put(`/api/lms-students/${sn}`, v));
    });
    body.querySelector('[data-act="guardian"]')?.addEventListener('click', async () => {
      const v = await openFormModal({ title: '보호자 정보', fields: [
        { name: 'name', label: '이름', required: true, value: d.guardianName || '' },
        { name: 'phone', label: '연락처', required: true, value: d.guardianPhone || '' },
        { name: 'relation', label: '관계', type: 'select', value: d.guardianRelation || '', options: [['', '선택'], ['모', '모'], ['부', '부'], ['기타', '기타']] },
        { name: 'alimtalkOptin', label: '알림톡 수신', type: 'select', value: d.alimtalkOptin || 'Y', options: [['Y', '동의'], ['N', '거부']] },
      ] });
      if (!v) return;
      run(() => api.put(`/api/lms-students/${sn}/guardian`, v));
    });
    body.querySelector('[data-act="account"]')?.addEventListener('click', async () => {
      const q = await openFormModal({ title: '학습 계정 검색', message: '레거시 수강생(회원) 계정을 아이디·이름·휴대폰으로 검색합니다 (2자 이상).', fields: [{ name: 'q', label: '검색어', required: true, value: d.name || '' }], submitLabel: '검색' });
      if (!q) return;
      let list = [];
      try { list = await api.get('/api/lms-students/accounts', { q: q.q }); } catch (err) { error.textContent = err.message; return; }
      if (!list.length) { error.textContent = '검색 결과가 없습니다.'; return; }
      const v = await openFormModal({ title: '계정 선택', fields: [{ name: 'userid', label: '계정', type: 'select', required: true, options: [...list.map((u) => [u.userid, `${u.username || ''} (${u.userid}${u.mobile ? ` · ${u.mobile}` : ''})${u.linkedStudentSn ? ` — 이미 #${u.linkedStudentSn} 연결` : ''}`]), ['', '연결 해제']] }], submitLabel: '연결' });
      if (!v) return;
      run(() => api.put(`/api/lms-students/${sn}`, { userid: v.userid || null }));
    });
  }
  try { render(await api.get(`/api/lms-students/${sn}`)); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}
