// 반 운영 (4단계). Route: #/classes[?sn=]
// 반 목록 → 반 모달(학생 목록·정보 수정·회차 생성·월별 회차) → 회차 클릭 시 출석부 모달(출결 + 데일리 테스트). 강사는 자기 반만.
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { AREA_LABEL, kst, myRole } from './levelTests.js';
import { STUDENT_STATUS } from './lmsStudents.js';
import { onlineAccountBadge, onlineAccountText, studentIdentityHtml, studentIdentityText } from '../studentIdentity.js';

const SESSION = { PLANNED: { label: '예정', pill: 'pill-received' }, HELD: { label: '진행', pill: 'pill-done' }, CANCELLED: { label: '휴강', pill: 'pill-cancelled' } };
export const ATT = { PRESENT: '출석', LATE: '지각', ABSENT: '결석', EXCUSED: '공결' };
const DAY = { MON: '월', TUE: '화', WED: '수', THU: '목', FRI: '금', SAT: '토', SUN: '일' };
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));
const hm = (t) => (t ? String(t).slice(0, 5) : '');
const lessonTime = (s) => s.startTime ? `${hm(s.startTime)}${s.endTime ? `~${hm(s.endTime)}` : ''}` : '시간 미등록';
const days = (w) => (w ? String(w).split(',').filter(Boolean).map((d) => DAY[d] || d).join('') : '-');
const pillOf = (map, s) => `<span class="pill ${map[s]?.pill || 'pill-cancelled'}">${esc(map[s]?.label || s || '-')}</span>`;
const ym = (d = new Date()) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
const monthRange = (m) => { const [y, mo] = m.split('-').map(Number); const last = new Date(y, mo, 0).getDate(); return { from: `${m}-01`, to: `${m}-${String(last).padStart(2, '0')}` }; };

export function renderClasses(view, query = {}) {
  view.innerHTML = `
    <div class="page-head">
      <div><h1>반 운영</h1><p>반 정보와 학생, 회차(수업일)와 출석부를 관리합니다. 강사는 담당 반만 보입니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <label><input type="checkbox" name="active" checked> 운영 중만</label>
        <span class="grow"></span>
        <button class="btn btn-neutral" type="button" data-act="new" hidden>반 추가</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const form = view.querySelector('form');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => 0),
      { headerName: '반', field: 'name', minWidth: 160, cellClass: 'cell-link' },
      { headerName: '레벨', field: 'levelCode', minWidth: 70, valueFormatter: (p) => dash(p.value) },
      { headerName: '강사', field: 'teacherName', minWidth: 110, valueFormatter: (p) => p.value || p.data.teacherUserid || '-' },
      { headerName: '요일', field: 'weekdays', minWidth: 90, valueFormatter: (p) => days(p.value) },
      { headerName: '시간', field: 'startTime', minWidth: 120, valueFormatter: (p) => (p.value ? `${hm(p.value)}~${hm(p.data.endTime)}` : '-') },
      { headerName: '인원', field: 'members', minWidth: 90, valueFormatter: (p) => `${p.value}${p.data.capacity ? ` / ${p.data.capacity}` : ''}` },
      { headerName: '진행 회차', field: 'heldSessions', minWidth: 90 },
      { headerName: '다음 수업', field: 'nextSession', minWidth: 110, valueFormatter: (p) => dash(p.value) },
      { headerName: '상태', field: 'status', minWidth: 90, cellRenderer: (p) => (p.value === 'ACTIVE' ? '<span class="pill pill-done">운영</span>' : '<span class="pill pill-cancelled">종료</span>') },
    ],
    onRowClicked: (row) => openClassModal(row.sn, load),
    clientPaging: true,
  });
  myRole().then((r) => { if (r === 'OWNER') form.querySelector('[data-act="new"]').hidden = false; });
  form.active.addEventListener('change', load);
  form.querySelector('[data-act="new"]').addEventListener('click', async () => {
    const v = await classForm();
    if (!v) return;
    try { const d = await api.post('/api/classes', v); load(); openClassModal(d.sn, load); } catch (err) { await confirmModal('등록 실패', err.message, { submitLabel: '확인' }); }
  });
  async function load() {
    grid.loading();
    try {
      const [rows, today] = await Promise.all([api.get('/api/classes', { active: form.active.checked }), api.get('/api/sessions')]);
      grid.setData(rows, { page: 1, totalPages: 1, totalItems: rows.length });
      const pending = today.filter((s) => s.status !== 'CANCELLED' && Number(s.recorded) < Number(s.members)).length;
      kpis.innerHTML = `<span class="intake-kpi"><small>반</small><b>${fmt.number(rows.length)}</b></span><span class="intake-kpi"><small>오늘 수업</small><b>${fmt.number(today.length)}</b></span><span class="intake-kpi ${pending ? 'is-warn' : ''}"><small>오늘 출결 미입력</small><b>${fmt.number(pending)}</b></span>`;
    } catch (err) { grid.showMessage(err.message); }
  }
  load();
  if (query.sn) openClassModal(Number(query.sn), load);
  return () => grid.destroy();
}

async function classForm(c = {}) {
  const v = await openFormModal({
    title: c.sn ? '반 정보 수정' : '반 추가',
    fields: [
      { name: 'name', label: '반 이름', required: true, value: c.name || '', placeholder: '예: 중2 B반 (월수금)' },
      { name: 'levelCode', label: '레벨', value: c.levelCode || '' },
      { name: 'teacherUserid', label: '담당 강사 ID', value: c.teacherUserid || '', placeholder: 'wiz_admin 아이디' },
      { name: 'weekdays', label: '요일', value: c.weekdays || '', placeholder: 'MON,WED,FRI' },
      { name: 'startTime', label: '시작', type: 'time', value: hm(c.startTime) },
      { name: 'endTime', label: '종료', type: 'time', value: hm(c.endTime) },
      { name: 'capacity', label: '정원', type: 'number', value: c.capacity ?? '' },
    ],
  });
  if (!v) return null;
  return { ...v, capacity: v.capacity ? Number(v.capacity) : null };
}

export async function openClassModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="반 상세">
      <header class="record-modal__head"><div><h2>반 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body intake-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><button type="button" class="btn btn-neutral" data-close>닫기</button></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  const body = wrap.querySelector('.intake-modal__body');
  const head = wrap.querySelector('.record-modal__head p');
  const error = wrap.querySelector('.form-error');
  const role = await myRole();
  const canEdit = role === 'OWNER' || role === 'COUNSELOR';
  let month = ym();

  async function run(fn) { error.textContent = ''; try { await fn(); await render(); onChange(); } catch (err) { error.textContent = err.message; } }
  async function render() {
    const [d, sessions] = await Promise.all([api.get(`/api/classes/${sn}`), api.get(`/api/classes/${sn}/sessions`, monthRange(month))]);
    head.textContent = `${d.name} · 레벨 ${dash(d.levelCode)} · ${d.teacherName || d.teacherUserid || '강사 미정'} · ${days(d.weekdays)} ${hm(d.startTime)}${d.startTime ? `~${hm(d.endTime)}` : ''} · ${d.members}${d.capacity ? `/${d.capacity}` : ''}명`;
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>학생 <small>${d.students.length}명</small></h3>
        <div class="intake-timeline" style="max-height:300px"><table class="score-table"><thead><tr><th>이름</th><th>학년</th><th>상태</th><th>레벨</th><th>배정일</th><th>결석</th><th>보호자</th></tr></thead><tbody>
          ${d.students.map((s) => `<tr><td><span class="student-identity"><a href="#/lms-students?sn=${s.sn}">${esc(s.name)}</a>${onlineAccountBadge(s.onlineId)}</span></td><td>${esc(dash(s.grade))}</td><td>${pillOf(STUDENT_STATUS, s.status)}</td><td>${esc(dash(s.levelCode))}</td><td>${esc(s.joinedAt)}</td><td>${s.absences}</td><td>${esc(dash(s.guardianPhone))}</td></tr>`).join('') || '<tr><td colspan="7" class="hint">배정된 학생이 없습니다. 학생 관리 또는 진단서 확정에서 배정합니다.</td></tr>'}
        </tbody></table></div>
        <h3>반 정보</h3>
        <dl class="record-modal__fields intake-modal__fields"><dt>요일 · 시간</dt><dd>${esc(days(d.weekdays))} ${esc(hm(d.startTime))}${d.startTime ? `~${esc(hm(d.endTime))}` : ''}</dd><dt>정원</dt><dd>${d.capacity ?? '제한 없음'}</dd><dt>회차</dt><dd>예정 ${d.sessionCounts.PLANNED} · 진행 ${d.sessionCounts.HELD} · 휴강 ${d.sessionCounts.CANCELLED}</dd><dt>상태</dt><dd>${d.status === 'ACTIVE' ? '운영' : '종료'}</dd></dl>
        ${canEdit ? '<div class="intake-modal__row"><button type="button" class="btn btn-neutral" data-act="edit">반 정보 수정</button></div>' : ''}
      </section>
      <section class="intake-modal__col">
        <h3>회차 · 출석부 <small>${esc(month)}</small></h3>
        <div class="intake-modal__row" style="margin:0 0 8px">
          <button type="button" class="btn btn-neutral" data-month="-1">◀</button><input class="input" type="month" name="month" value="${esc(month)}" style="width:150px"><button type="button" class="btn btn-neutral" data-month="1">▶</button>
          <span class="grow"></span>
          <button type="button" class="btn btn-primary" data-act="generate" title="반 요일 규칙으로 이 달 수업일을 만듭니다">이 달 회차 생성</button>
          <button type="button" class="btn btn-neutral" data-act="add">회차 추가</button>
        </div>
        <div class="intake-timeline" style="max-height:420px"><table class="score-table"><thead><tr><th>#</th><th>날짜·시간</th><th>상태</th><th>출결</th><th>테스트</th><th>주제</th><th></th></tr></thead><tbody>
          ${sessions.map((x) => `<tr><td>${x.sessionNo}</td><td>${esc(x.sessionDate)}<small class="hint" style="display:block">${esc(lessonTime(x))}</small></td><td>${pillOf(SESSION, x.status)}</td><td>${x.recorded ? `출 ${x.present} · 지 ${x.late} · 결 ${x.absent} · 공 ${x.excused}` : '<span class="hint">미입력</span>'}</td><td>${x.dailyTests || '-'}</td><td title="${esc(x.topic || '')}">${esc(dash(x.topic))}</td><td><button type="button" class="btn btn-primary" data-session="${x.sn}">출석부</button></td></tr>`).join('') || '<tr><td colspan="7" class="hint">이 달 회차가 없습니다. "이 달 회차 생성" 을 누르세요.</td></tr>'}
        </tbody></table></div>
      </section>`;
    body.querySelectorAll('a').forEach((a) => a.addEventListener('click', close));
    body.querySelectorAll('[data-month]').forEach((b) => b.addEventListener('click', () => { const [y, m] = month.split('-').map(Number); const dt = new Date(y, m - 1 + Number(b.dataset.month), 1); month = ym(dt); render(); }));
    body.querySelector('input[name=month]').addEventListener('change', (e) => { if (e.target.value) { month = e.target.value; render(); } });
    body.querySelector('[data-act="generate"]').addEventListener('click', async () => {
      const r = monthRange(month);
      if (!await confirmModal('회차 생성', `${d.name} 반의 ${month} 수업일(${days(d.weekdays)})에 회차를 만듭니다. 이미 있는 날짜는 건너뜁니다.`, { danger: false, submitLabel: '생성' })) return;
      run(async () => { const res = await api.post(`/api/classes/${sn}/sessions/generate`, r); if (!res.created) error.textContent = '새로 만들 회차가 없습니다 (요일 규칙·기존 회차 확인).'; });
    });
    body.querySelector('[data-act="add"]').addEventListener('click', async () => {
      const v = await openFormModal({ title: '회차 추가 (보강 등)', fields: [{ name: 'sessionDate', label: '날짜', type: 'date', required: true, value: `${month}-01` }, { name: 'startTime', label: '시작', type: 'time', value: hm(d.startTime) }, { name: 'endTime', label: '종료', type: 'time', value: hm(d.endTime) }, { name: 'topic', label: '주제' }, { name: 'material', label: '교재·범위' }, { name: 'homeworkPlan', label: '숙제 계획' }] });
      if (!v) return;
      run(() => api.post(`/api/classes/${sn}/sessions`, v));
    });
    body.querySelector('[data-act="edit"]')?.addEventListener('click', async () => { const v = await classForm(d); if (!v) return; run(() => api.put(`/api/classes/${sn}`, v)); });
    body.querySelectorAll('[data-session]').forEach((b) => b.addEventListener('click', () => openAttendanceModal(Number(b.dataset.session), () => { render(); onChange(); })));
  }
  try { await render(); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}

export async function openAttendanceModal(sessionSn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="출석부">
      <header class="record-modal__head"><div><h2>출석부</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body intake-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><button type="button" class="btn btn-neutral" data-close>닫기</button></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  const body = wrap.querySelector('.intake-modal__body');
  const head = wrap.querySelector('.record-modal__head');
  const error = wrap.querySelector('.form-error');
  async function run(fn) { error.textContent = ''; try { render(await fn()); onChange(); } catch (err) { error.textContent = err.message; } }
  let pane = 'test';
  const HW_ST = { ASSIGNED: ['미제출', 'pill-received'], SUBMITTED: ['제출', 'pill-contacted'], REVIEWED: ['검토완료', 'pill-reserved'], COMPLETED: ['완료', 'pill-done'] };
  /** "이 회차 숙제" 탭: 숙제 계획 + 수업일~다음 수업 전까지 이 반에 배포된 숙제와 학생별 제출 현황, 그리고 배포. */
  async function loadHomework() {
    const box = body.querySelector('[data-pane="hw"]');
    if (!box) return;
    try {
      const [h, approved] = await Promise.all([api.get(`/api/sessions/${sessionSn}/homework`), api.get('/api/homework', { status: 'APPROVED', page: 1, size: 100 }).then((r) => r.items)]);
      const given = new Set(h.homeworks.map((x) => x.homeworkSn));
      // AI 보충 세트는 학생 한 명용이라 반 전체 배포 목록에서 뺀다 (숙제 화면에서 개별 배포)
      const options = approved.filter((x) => !given.has(x.sn) && x.source !== 'AI');
      box.innerHTML = `
        <h3>숙제 계획</h3>
        <p class="intake-modal__message" style="margin:0 0 10px">${h.homeworkPlan ? esc(h.homeworkPlan) : '<span class="hint">계획이 없습니다. 왼쪽 "회차 정보"에서 입력할 수 있습니다.</span>'}</p>
        <h3>배포된 숙제 <small>${h.homeworks.length}건 · ${esc(h.sessionDate)} ~ ${esc(h.nextSessionDate || '다음 수업')} 전</small></h3>
        ${h.homeworks.length ? `<div class="intake-timeline" style="max-height:250px">${h.homeworks.map((x) => `
          <div style="padding:8px 0;border-bottom:1px solid var(--line)">
            <div class="intake-modal__row" style="margin:0"><a class="cell-link" href="#/homework?sn=${x.homeworkSn}" data-leave><b>${esc(x.title)}</b></a><span class="grow"></span><small class="hint">제출 ${x.submitted}/${x.assigned} · 마감 ${esc(x.dueAt ? String(x.dueAt).slice(5, 16) : '없음')}</small></div>
            <div style="display:flex;flex-wrap:wrap;gap:6px;margin-top:6px">${x.students.map((st) => `<span class="pill ${HW_ST[st.status]?.[1] || ''}" title="${esc(st.score === null || st.score === undefined ? '' : `${Number(st.score)} / ${Number(st.maxScore)}`)}">${esc(st.studentName)} · ${esc(onlineAccountText(st.onlineId))} · ${esc(HW_ST[st.status]?.[0] || st.status)}</span>`).join('')}</div>
          </div>`).join('')}</div>` : '<p class="hint">이 회차에 배포된 숙제가 없습니다.</p>'}
        <h3>숙제 배포</h3>
        ${h.canAssign ? `<form class="intake-modal__action" data-form="hw">
          <label>승인된 숙제<select class="select" name="homeworkSn" required style="min-width:100%"><option value="">선택</option>${options.map((x) => `<option value="${x.sn}">${esc(x.title)} · ${x.itemCount ?? '?'}문항</option>`).join('')}</select></label>
          <label>마감<input class="input" type="datetime-local" name="dueAt" value="${esc(String(h.defaultDueAt).replace(' ', 'T').slice(0, 16))}"></label>
          <div class="intake-modal__row"><span class="hint">반 전체(현재 소속)에게 배포합니다. 마감 기본값은 다음 수업일 09:00.</span><span class="grow"></span><button type="submit" class="btn btn-primary">배포</button></div>
        </form>` : '<p class="hint">수업일부터 다음 수업 전까지만 이 회차 숙제로 배포할 수 있습니다. 지난 회차는 숙제 화면에서 배포하세요.</p>'}`;
      box.querySelectorAll('[data-leave]').forEach((a) => a.addEventListener('click', close));
      box.querySelector('[data-form="hw"]')?.addEventListener('submit', async (e) => {
        e.preventDefault();
        const f = e.currentTarget;
        error.textContent = '';
        try {
          const r = await api.post(`/api/sessions/${sessionSn}/homework`, { homeworkSn: Number(f.homeworkSn.value), dueAt: f.dueAt.value ? `${f.dueAt.value.replace('T', ' ')}:00` : null });
          if (!r.assigned) error.textContent = '새로 배포된 학생이 없습니다 (이미 배포된 숙제).';
          loadHomework();
        } catch (err) { error.textContent = err.message; }
      });
    } catch (err) { box.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
  }
  function render(d) {
    head.querySelector('h2').textContent = `출석부 · ${d.className} ${d.sessionNo}회차`;
    head.querySelector('p').textContent = `${d.sessionDate} ${lessonTime(d)} · ${SESSION[d.status]?.label || d.status}${d.topic ? ` · ${d.topic}` : ''}`;
    const tests = {};
    (d.dailyTests || []).forEach((t) => { (tests[t.testName] ||= { areaCode: t.areaCode, maxScore: t.maxScore, rows: {} }).rows[t.studentSn] = t.score; });
    const testNames = Object.keys(tests);
    const cancelled = d.status === 'CANCELLED';
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>출결 <small>${d.students.filter((s) => s.status).length} / ${d.students.length} 입력</small></h3>
        <form data-form="att">
          <div class="intake-timeline" style="max-height:440px"><table class="score-table att-table"><thead><tr><th>이름</th><th>학년</th>${Object.entries(ATT).map(([k, l]) => `<th>${l}</th>`).join('')}<th>입력 시각</th><th>비고</th></tr></thead><tbody>
            ${d.students.map((s) => `<tr><td>${studentIdentityHtml(s.name, s.onlineId)}</td><td>${esc(dash(s.grade))}</td>${Object.keys(ATT).map((k) => `<td><input type="radio" name="st-${s.studentSn}" value="${k}" ${s.status === k ? 'checked' : ''} ${cancelled ? 'disabled' : ''} aria-label="${esc(s.name)} ${ATT[k]}"></td>`).join('')}<td>${esc(kst(s.recordedAt))}</td><td><input class="input" name="note-${s.studentSn}" value="${esc(s.note || '')}" maxlength="200" placeholder="비고" style="height:28px;min-width:90px" ${cancelled ? 'disabled' : ''}></td></tr>`).join('') || '<tr><td colspan="8" class="hint">이 날짜에 반에 속한 학생이 없습니다.</td></tr>'}
          </tbody></table></div>
          ${cancelled ? '<p class="hint">휴강 처리된 회차입니다.</p>' : `<div class="intake-modal__row"><button type="button" class="btn btn-neutral" data-act="all-present">전원 출석</button><span class="grow"></span><button type="submit" class="btn btn-primary">출결 저장</button></div>`}
        </form>
        <div class="intake-modal__row"><button type="button" class="btn btn-neutral" data-status="${cancelled ? 'PLANNED' : 'CANCELLED'}">${cancelled ? '휴강 취소' : '휴강 처리'}</button><button type="button" class="btn btn-neutral" data-act="topic">주제·숙제 계획</button></div>
      </section>
      <section class="intake-modal__col">
        <div class="chips" role="tablist" aria-label="회차 기록" style="margin-bottom:10px">
          <button type="button" class="chip ${pane === 'test' ? 'active' : ''}" role="tab" aria-selected="${pane === 'test'}" data-pane-tab="test">데일리 테스트</button>
          <button type="button" class="chip ${pane === 'hw' ? 'active' : ''}" role="tab" aria-selected="${pane === 'hw'}" data-pane-tab="hw">이 회차 숙제</button>
        </div>
        <div data-pane="test" ${pane === 'test' ? '' : 'hidden'}>
        <h3>데일리 테스트 <small>${testNames.length}건</small></h3>
        ${testNames.length ? `<div class="intake-timeline" style="max-height:220px"><table class="score-table"><thead><tr><th>이름</th>${testNames.map((n) => `<th title="${esc(n)}">${esc(n)}<br><small>${esc(AREA_LABEL[tests[n].areaCode] || tests[n].areaCode || '')} / ${tests[n].maxScore}</small></th>`).join('')}</tr></thead><tbody>
          ${d.students.map((s) => `<tr><td>${studentIdentityHtml(s.name, s.onlineId)}</td>${testNames.map((n) => `<td>${tests[n].rows[s.studentSn] ?? '<span class="hint">-</span>'}</td>`).join('')}</tr>`).join('')}</tbody></table></div>` : '<p class="hint">기록된 테스트가 없습니다.</p>'}
        <h3>테스트 점수 입력</h3>
        <form class="intake-modal__action" data-form="test" ${cancelled ? 'hidden' : ''}>
          <div class="intake-modal__row" style="margin:0"><input class="input" name="testName" placeholder="테스트 이름 (예: 어휘 3과)" required maxlength="100" style="flex:1;min-width:0"><select class="select" name="areaCode" style="min-width:100px"><option value="">영역</option>${Object.entries(AREA_LABEL).map(([k, l]) => `<option value="${k}">${l}</option>`).join('')}</select><input class="input" name="maxScore" type="number" min="1" value="100" style="width:80px" aria-label="만점"></div>
          <div class="intake-timeline" style="max-height:260px"><table class="score-table"><thead><tr><th>이름</th><th>점수</th></tr></thead><tbody>
            ${d.students.map((s) => `<tr><td>${studentIdentityHtml(s.name, s.onlineId)}</td><td><input class="input" type="number" step="0.5" min="0" name="score-${s.studentSn}" style="height:28px;width:90px" placeholder="미응시"></td></tr>`).join('')}
          </tbody></table></div>
          <div class="intake-modal__row"><span class="hint">같은 이름의 테스트를 다시 저장하면 덮어씁니다.</span><span class="grow"></span><button type="submit" class="btn btn-primary">점수 저장</button></div>
        </form>
        </div>
        <div data-pane="hw" ${pane === 'hw' ? '' : 'hidden'}><p class="hint">불러오는 중…</p></div>
      </section>`;
    body.querySelectorAll('[data-pane-tab]').forEach((b) => b.addEventListener('click', () => {
      pane = b.dataset.paneTab;
      body.querySelectorAll('[data-pane-tab]').forEach((x) => { x.classList.toggle('active', x === b); x.setAttribute('aria-selected', String(x === b)); });
      body.querySelectorAll('[data-pane]').forEach((x) => { x.hidden = x.dataset.pane !== pane; });
      if (pane === 'hw') loadHomework();
    }));
    if (pane === 'hw') loadHomework();
    const attForm = body.querySelector('[data-form="att"]');
    attForm.querySelector('[data-act="all-present"]')?.addEventListener('click', () => { d.students.forEach((s) => { const r = attForm.querySelector(`input[name="st-${s.studentSn}"][value="PRESENT"]`); if (r && !attForm.querySelector(`input[name="st-${s.studentSn}"]:checked`)) r.checked = true; }); });
    attForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const items = d.students.map((s) => { const r = attForm.querySelector(`input[name="st-${s.studentSn}"]:checked`); return r ? { studentSn: s.studentSn, status: r.value, note: attForm.elements[`note-${s.studentSn}`].value.trim() || null } : null; }).filter(Boolean);
      if (!items.length) { error.textContent = '출결을 하나 이상 선택하세요.'; return; }
      run(() => api.put(`/api/sessions/${sessionSn}/attendance`, { items }));
    });
    body.querySelector('[data-form="test"]').addEventListener('submit', (e) => {
      e.preventDefault();
      const f = e.currentTarget;
      const items = d.students.map((s) => ({ studentSn: s.studentSn, score: f.elements[`score-${s.studentSn}`].value === '' ? null : Number(f.elements[`score-${s.studentSn}`].value) }));
      run(() => api.put(`/api/sessions/${sessionSn}/daily-tests`, { testName: f.testName.value.trim(), areaCode: f.areaCode.value || null, maxScore: Number(f.maxScore.value), items }));
    });
    body.querySelector('[data-status]').addEventListener('click', async (e) => {
      const next = e.currentTarget.dataset.status;
      if (next === 'CANCELLED' && !await confirmModal('휴강 처리', '이 회차를 휴강으로 표시합니다. 출결 입력이 막힙니다.', { submitLabel: '휴강' })) return;
      run(() => api.patch(`/api/sessions/${sessionSn}`, { status: next }).then(() => api.get(`/api/sessions/${sessionSn}/attendance`)));
    });
    body.querySelector('[data-act="topic"]').addEventListener('click', async () => {
      const v = await openFormModal({ title: '회차 정보', fields: [{ name: 'startTime', label: '시작', type: 'time', value: hm(d.startTime) }, { name: 'endTime', label: '종료', type: 'time', value: hm(d.endTime) }, { name: 'topic', label: '주제', value: d.topic || '' }, { name: 'material', label: '교재·범위', value: d.material || '' }, { name: 'homeworkPlan', label: '숙제 계획', type: 'textarea', value: d.homeworkPlan || '' }] });
      if (!v) return;
      run(() => api.patch(`/api/sessions/${sessionSn}`, v).then(() => api.get(`/api/sessions/${sessionSn}/attendance`)));
    });
  }
  try { render(await api.get(`/api/sessions/${sessionSn}/attendance`)); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}

const attendanceToday = () => new Date(Date.now() + 9 * 3600000).toISOString().slice(0, 10);
const attendanceDate = (value) => /^\d{4}-\d{2}-\d{2}$/.test(value || '') && !Number.isNaN(Date.parse(`${value}T00:00:00Z`)) ? value : attendanceToday();
const shiftAttendanceDay = (value, days) => new Date(Date.parse(`${value}T00:00:00Z`) + days * 86400000).toISOString().slice(0, 10);
const shiftAttendanceMonth = (value, months) => {
  const d = new Date(`${value.slice(0, 7)}-01T00:00:00Z`);
  d.setUTCMonth(d.getUTCMonth() + months);
  return d.toISOString().slice(0, 10);
};
const attendanceRange = (mode, date) => {
  if (mode === 'day') return { from: date, to: date };
  if (mode === 'month') return monthRange(date.slice(0, 7));
  const monday = shiftAttendanceDay(date, -((new Date(`${date}T00:00:00Z`).getUTCDay() + 6) % 7));
  return { from: monday, to: shiftAttendanceDay(monday, 6) };
};

/** 기간별 출석부. URL의 mode/date/classSn으로 과거 화면을 다시 열 수 있다. */
export function renderAttendance(view, query = {}) {
  let mode = ['day', 'week', 'month'].includes(query.mode) ? query.mode : 'day';
  let date = attendanceDate(query.date);
  let classSn = Number(query.classSn) || 0;
  let viewKind = query.view === 'students' ? 'students' : 'sessions';
  let requestId = 0;
  let sessionRows = [];
  let studentRows = [];
  view.innerHTML = `
    <div class="page-head">
      <div><h1>출석부</h1><p>일·주·월별 출결을 확인하고 회차를 눌러 학생별 기록을 입력합니다. 과거 날짜도 조회할 수 있습니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <div class="attendance-controls">
        <div class="attendance-modes" role="tablist" aria-label="조회 단위">
          <button type="button" data-mode="day" role="tab">일별</button><button type="button" data-mode="week" role="tab">주별</button><button type="button" data-mode="month" role="tab">월별</button>
        </div>
        <div class="attendance-nav"><button type="button" class="btn btn-neutral" data-shift="-1" aria-label="이전 기간">◀</button><input class="input" type="date" aria-label="조회 날짜"><button type="button" class="btn btn-neutral" data-shift="1" aria-label="다음 기간">▶</button><button type="button" class="btn btn-neutral" data-today>오늘</button></div>
        <label class="attendance-class-filter">반 <select class="select" aria-label="반 필터"><option value="0">전체 반</option></select></label>
        <span class="grow"></span><a class="btn btn-neutral" href="#/classes">반 운영</a>
      </div>
      <div class="attendance-period" aria-live="polite"></div>
      <div class="attendance-days" aria-label="수업일 바로가기" hidden></div>
      <div class="attendance-modes attendance-view-modes" role="tablist" aria-label="출석부 보기"><button type="button" data-view="sessions" role="tab">회차별</button><button type="button" data-view="students" role="tab">학생별</button></div>
      <div id="grid"></div>
    </div>`;
  const controls = view.querySelector('.attendance-controls');
  const dateInput = controls.querySelector('input');
  const classSelect = controls.querySelector('select');
  const period = view.querySelector('.attendance-period');
  const dayStrip = view.querySelector('.attendance-days');
  const kpis = view.querySelector('.intake-kpis');
  const viewModes = view.querySelector('.attendance-view-modes');
  const sessionColumns = [
    rowNumberCol(() => 0),
    { headerName: '수업일', field: 'sessionDate', minWidth: 115 },
    { headerName: '시간', field: 'startTime', minWidth: 120, valueFormatter: (p) => lessonTime(p.data) },
    { headerName: '반', field: 'className', minWidth: 180, cellClass: 'cell-link' },
    { headerName: '회차', field: 'sessionNo', minWidth: 70 },
    { headerName: '강사', field: 'teacherName', minWidth: 110, valueFormatter: (p) => p.value || p.data.teacherUserid || '-' },
    { headerName: '당시 인원', field: 'members', minWidth: 90 },
    { headerName: '출결 입력', field: 'recorded', minWidth: 110, cellRenderer: (p) => (p.data.status === 'CANCELLED' ? '<span class="pill pill-cancelled">휴강</span>' : Number(p.value) >= Number(p.data.members) && Number(p.data.members) > 0 ? '<span class="pill pill-done">완료</span>' : `<span class="pill pill-reserved">${p.value} / ${p.data.members}</span>`) },
    { headerName: '출석 현황', minWidth: 230, valueGetter: (p) => p.data.status === 'CANCELLED' ? '휴강' : `출석 ${p.data.present} · 지각 ${p.data.late} · 결석 ${p.data.absent} · 공결 ${p.data.excused}` },
    { headerName: '주제', field: 'topic', minWidth: 150, valueFormatter: (p) => dash(p.value) },
  ];
  const studentColumns = [
    { ...rowNumberCol(() => 0), colId: 'studentRow' },
    { headerName: '학생', field: 'name', colId: 'studentName', minWidth: 240, cellRenderer: (p) => studentIdentityHtml(p.data.name, p.data.onlineId), valueFormatter: (p) => studentIdentityText(p.data.name, p.data.onlineId) },
    { headerName: '반', field: 'className', colId: 'studentClass', minWidth: 190 },
    { headerName: '대상 회차', field: 'sessions', colId: 'studentSessions', minWidth: 90 },
    { headerName: '입력', field: 'recorded', colId: 'studentRecorded', minWidth: 80 },
    { headerName: '출석', field: 'present', colId: 'studentPresent', minWidth: 80 },
    { headerName: '지각', field: 'late', colId: 'studentLate', minWidth: 80 },
    { headerName: '결석', field: 'absent', colId: 'studentAbsent', minWidth: 80 },
    { headerName: '공결', field: 'excused', colId: 'studentExcused', minWidth: 80 },
    { headerName: '출석률', colId: 'studentRate', minWidth: 90, valueGetter: (p) => { const s = p.data; const n = Number(s.present) + Number(s.late) + Number(s.absent); return n ? `${Math.round((Number(s.present) + Number(s.late)) * 100 / n)}%` : '–'; } },
  ];
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: sessionColumns,
    onRowClicked: (row) => { if (viewKind === 'sessions') openAttendanceModal(row.sn, load); },
    clientPaging: true,
  });
  const renderGrid = () => {
    viewModes.querySelectorAll('[data-view]').forEach((b) => { b.classList.toggle('active', b.dataset.view === viewKind); b.setAttribute('aria-selected', String(b.dataset.view === viewKind)); });
    grid.api.setGridOption('columnDefs', viewKind === 'sessions' ? sessionColumns : studentColumns);
    grid.api.resetColumnState();
    grid.api.sizeColumnsToFit();
    const all = viewKind === 'sessions' ? sessionRows : studentRows;
    const rows = classSn ? all.filter((s) => Number(s.classSn) === classSn) : all;
    grid.setData(rows, { page: 1, totalPages: 1, totalItems: rows.length });
  };
  const updateUrl = () => {
    const params = new URLSearchParams({ mode, date, view: viewKind });
    if (classSn) params.set('classSn', String(classSn));
    history.replaceState(null, '', `${location.pathname}${location.search}#/attendance?${params}`);
  };
  const refreshControls = () => {
    controls.querySelectorAll('[data-mode]').forEach((b) => { b.classList.toggle('active', b.dataset.mode === mode); b.setAttribute('aria-selected', String(b.dataset.mode === mode)); });
    dateInput.type = mode === 'month' ? 'month' : 'date';
    dateInput.value = mode === 'month' ? date.slice(0, 7) : date;
    const range = attendanceRange(mode, date);
    period.textContent = mode === 'day' ? `${range.from} 수업` : mode === 'week' ? `${range.from} ~ ${range.to} 수업` : `${date.slice(0, 4)}년 ${Number(date.slice(5, 7))}월 수업`;
    updateUrl();
    return range;
  };
  async function load() {
    const current = ++requestId;
    const range = refreshControls();
    grid.loading();
    try {
      const [all, students] = await Promise.all([api.get('/api/sessions', range), api.get('/api/sessions/students', range)]);
      if (current !== requestId) return;
      sessionRows = all;
      studentRows = students;
      renderGrid();
      const rows = classSn ? all.filter((s) => Number(s.classSn) === classSn) : all;
      const valid = rows.filter((s) => s.status !== 'CANCELLED');
      const complete = valid.filter((s) => Number(s.members) > 0 && Number(s.recorded) >= Number(s.members)).length;
      const pending = valid.filter((s) => Number(s.members) > 0 && Number(s.recorded) < Number(s.members)).length;
      const total = (key) => valid.reduce((n, s) => n + Number(s[key] || 0), 0);
      const present = total('present');
      const late = total('late');
      const absent = total('absent');
      const excused = total('excused');
      const rate = present + late + absent ? `${Math.round((present + late) * 100 / (present + late + absent))}%` : '–';
      kpis.innerHTML = `<span class="intake-kpi"><small>기간 수업</small><b>${fmt.number(rows.length)}</b></span><span class="intake-kpi"><small>입력 완료</small><b>${fmt.number(complete)}</b></span><span class="intake-kpi ${pending ? 'is-warn' : ''}"><small>출결 미입력</small><b>${fmt.number(pending)}</b></span><span class="intake-kpi"><small>출석률</small><b>${rate}</b></span>`;
      period.textContent += ` · 출석 ${fmt.number(present)} · 지각 ${fmt.number(late)} · 결석 ${fmt.number(absent)} · 공결 ${fmt.number(excused)}${rows.some((s) => s.status === 'CANCELLED') ? ` · 휴강 ${rows.filter((s) => s.status === 'CANCELLED').length}` : ''}`;
      const byDate = new Map();
      rows.forEach((s) => { const d = String(s.sessionDate).slice(0, 10); const v = byDate.get(d) || { sessions: 0, recorded: 0, members: 0 }; v.sessions++; if (s.status !== 'CANCELLED') { v.recorded += Number(s.recorded); v.members += Number(s.members); } byDate.set(d, v); });
      dayStrip.hidden = mode === 'day' || byDate.size === 0;
      dayStrip.innerHTML = [...byDate].map(([d, v]) => `<button type="button" class="attendance-day ${v.recorded < v.members ? 'is-warn' : ''}" data-date="${esc(d)}"><b>${esc(d.slice(5))}</b><span>${fmt.number(v.sessions)}회 수업</span><small>출결 ${fmt.number(v.recorded)} / ${fmt.number(v.members)}</small></button>`).join('');
    } catch (err) { if (current === requestId) { grid.showMessage(err.message); dayStrip.hidden = true; } }
  }
  api.get('/api/classes').then((classes) => {
    classSelect.innerHTML = `<option value="0">전체 반</option>${classes.map((c) => `<option value="${Number(c.sn)}">${esc(c.name)}${c.status === 'CLOSED' ? ' (종료)' : ''}</option>`).join('')}`;
    classSelect.value = String(classSn);
    if (classSelect.selectedIndex < 0) { classSn = 0; classSelect.value = '0'; }
  }).catch(() => {});
  controls.querySelectorAll('[data-mode]').forEach((b) => b.addEventListener('click', () => { mode = b.dataset.mode; if (mode === 'month') date = `${date.slice(0, 7)}-01`; load(); }));
  dateInput.addEventListener('change', () => { if (dateInput.value) { date = mode === 'month' ? `${dateInput.value}-01` : dateInput.value; load(); } });
  controls.querySelectorAll('[data-shift]').forEach((b) => b.addEventListener('click', () => {
    const n = Number(b.dataset.shift);
    date = mode === 'month' ? shiftAttendanceMonth(date, n) : shiftAttendanceDay(date, mode === 'week' ? n * 7 : n);
    load();
  }));
  controls.querySelector('[data-today]').addEventListener('click', () => { date = attendanceToday(); load(); });
  classSelect.addEventListener('change', () => { classSn = Number(classSelect.value); load(); });
  viewModes.querySelectorAll('[data-view]').forEach((b) => b.addEventListener('click', () => { viewKind = b.dataset.view; updateUrl(); renderGrid(); }));
  dayStrip.addEventListener('click', (event) => { const d = event.target.closest('[data-date]')?.dataset.date; if (d) { mode = 'day'; date = d; load(); } });
  load();
  return () => { requestId++; grid.destroy(); };
}
