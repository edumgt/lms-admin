// 숙제 · 오답 피드백 (5단계). Route: #/homework[?sn=]
// 문항 세트(강사 작성 / AI 보충) → 승인 → 반·학생 배포 → 제출(학생 화면 또는 대리 입력) → 자동 채점·검토 → AI 피드백 초안 → 강사 확정·발행.
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { AREA_LABEL, kst, myRole } from './levelTests.js';

const HW_STATUS = { DRAFT: { label: '초안', pill: 'pill-reserved' }, APPROVED: { label: '승인', pill: 'pill-done' } };
const AS_STATUS = { ASSIGNED: { label: '배포', pill: 'pill-received' }, SUBMITTED: { label: '제출', pill: 'pill-reserved' }, REVIEWED: { label: '검토', pill: 'pill-contacted' }, COMPLETED: { label: '완료', pill: 'pill-done' } };
const FB_STATUS = { DRAFT: '초안', APPROVED: '확정', PUBLISHED: '발행' };
const JOB = { QUEUED: '대기', RUNNING: '생성중', SUCCEEDED: '완료', FAILED: '실패', DEAD: '중단' };
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));
const pillOf = (map, s) => `<span class="pill ${map[s]?.pill || 'pill-cancelled'}">${esc(map[s]?.label || s || '-')}</span>`;

/** 문항 텍스트 ↔ 구조. 한 줄 = "문제 | 보기1;보기2;보기3 | 정답 | 해설(선택)". 보기 없으면 주관식.
 *  "[서술] 문제 | | | 채점 기준" 처럼 [서술] 또는 [논술]로 시작하면 서술형·논술 문항(ESSAY): 정답 없이 강사가 첨삭한다. */
const ESSAY_PREFIX = /^\[(서술|논술)\]\s*/;
function parseItems(text) {
  return String(text || '').split('\n').map((l) => l.trim()).filter(Boolean).map((l) => {
    const [question, choices = '', answer = '', explanation = ''] = l.split('|').map((s) => s.trim());
    if (ESSAY_PREFIX.test(question)) return { type: 'ESSAY', question: question.replace(ESSAY_PREFIX, ''), choices: [], answer: null, explanation: explanation || answer || null };
    return { question, choices: choices ? choices.split(';').map((s) => s.trim()).filter(Boolean) : [], answer: answer || null, explanation: explanation || null };
  });
}
const itemsText = (items) => (items || []).map((i) => [(i.type === 'ESSAY' ? '[서술] ' : '') + i.question, (i.choices || []).join(';'), i.answer || '', i.explanation || ''].join(' | ').replace(/( \| )+$/, '')).join('\n');
const ITEMS_HELP = '문항은 한 줄에 하나: 문제 | 보기1;보기2;보기3;보기4 | 정답 | 해설. 보기를 비우면 주관식, 정답(보기 번호 또는 텍스트)을 비우면 강사가 직접 채점합니다. 서술형·논술은 "[서술] 문제 | | | 채점 기준·모범 답안"처럼 [서술] 또는 [논술]로 시작하면 학생이 긴 글로 답하고 강사가 첨삭합니다. 학생은 모든 숙제에 파일을 첨부할 수 있습니다.';
const fileSize = (bytes) => (Number(bytes) >= 1048576 ? `${(Number(bytes) / 1048576).toFixed(1)}MB` : `${Math.max(1, Math.round(Number(bytes) / 1024))}KB`);

/** 첨삭 표시: 학생 답안과 첨삭본을 어절 단위로 비교해 지운 말은 <del>, 고쳐 쓴 말은 <ins> 로 보여 준다. (학생 화면과 같은 방식) */
function correctionDiff(before, after) {
  const a = String(before || '').split(/(\s+)/).filter(Boolean); const b = String(after || '').split(/(\s+)/).filter(Boolean);
  if (a.length * b.length > 4000000) return esc(after);
  const lcs = Array.from({ length: a.length + 1 }, () => new Uint16Array(b.length + 1));
  for (let i = a.length - 1; i >= 0; i -= 1) for (let j = b.length - 1; j >= 0; j -= 1) lcs[i][j] = a[i] === b[j] ? lcs[i + 1][j + 1] + 1 : Math.max(lcs[i + 1][j], lcs[i][j + 1]);
  const out = []; let i = 0; let j = 0;
  const push = (kind, text) => { const last = out[out.length - 1]; if (last && last[0] === kind) last[1] += text; else out.push([kind, text]); };
  while (i < a.length && j < b.length) {
    if (a[i] === b[j]) { push('same', a[i]); i += 1; j += 1; } else if (lcs[i + 1][j] >= lcs[i][j + 1]) { push('del', a[i]); i += 1; } else { push('ins', b[j]); j += 1; }
  }
  while (i < a.length) { push('del', a[i]); i += 1; }
  while (j < b.length) { push('ins', b[j]); j += 1; }
  return out.map(([kind, text]) => (kind === 'same' || /^\s+$/.test(text) ? esc(text) : `<${kind}>${esc(text)}</${kind}>`)).join('');
}

export function renderHomework(view, query = {}) {
  const state = { page: 1, status: '', source: '', q: '' };
  view.innerHTML = `
    <div class="page-head">
      <div><h1>숙제 · 오답 피드백</h1><p>문항 세트를 만들어 반이나 학생에게 배포하고, 제출된 답안·첨부파일을 채점·첨삭한 뒤 AI 피드백 초안을 확정해 발행합니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="상태 필터"></div>
        <select class="select" name="source" aria-label="출처"><option value="">출처 전체</option><option value="TEACHER">강사 작성</option><option value="AI">AI 보충</option></select>
        <input class="input grow" name="q" placeholder="제목" aria-label="검색어">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
        <button class="btn btn-neutral" type="button" data-act="new">숙제 만들기</button>
        <button class="btn btn-neutral" type="button" data-act="ai">AI 보충 숙제</button>
        <a class="btn btn-neutral" href="#/homework-review">제출 검토</a>
        <button class="btn btn-neutral" type="button" data-act="overdue" title="마감이 지난 미제출 숙제를 보호자에게 알립니다 (배포 건당 1회)">마감 지남 알림</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '제목', field: 'title', minWidth: 260, cellClass: 'cell-link' },
      { headerName: '출처', field: 'source', minWidth: 90, valueFormatter: (p) => (p.value === 'AI' ? 'AI 보충' : '강사') },
      { headerName: '영역', field: 'areaCode', minWidth: 80, valueFormatter: (p) => AREA_LABEL[p.value] || dash(p.value) },
      { headerName: '문항', field: 'itemCount', minWidth: 70, valueFormatter: (p) => dash(p.value) },
      { headerName: '상태', field: 'status', minWidth: 90, cellRenderer: (p) => pillOf(HW_STATUS, p.value) },
      { headerName: 'AI', field: 'aiJobStatus', minWidth: 80, valueFormatter: (p) => (p.data.source === 'AI' ? JOB[p.value] || dash(p.value) : '-') },
      { headerName: '배포 / 제출 / 검토', field: 'assignedCount', minWidth: 140, valueFormatter: (p) => `${p.value} / ${p.data.submittedCount} / ${p.data.reviewedCount}` },
      { headerName: '대상 학생', field: 'diagnosisStudentName', minWidth: 100, valueFormatter: (p) => dash(p.value) },
      { headerName: '작성', field: 'createdAt', minWidth: 150, valueFormatter: (p) => `${kst(p.value)} · ${p.data.createdBy || ''}` },
    ],
    onRowClicked: (row) => openHomeworkModal(row.sn, refresh),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => { state.page = Math.floor(((state.page - 1) * state.size) / size) + 1; state.size = size; load(); },
  });
  state.size = grid.pageSize;
  function renderChips(by = {}) {
    const total = Object.values(by).reduce((a, b) => a + Number(b || 0), 0);
    const items = [['', '전체', total], ...Object.entries(HW_STATUS).map(([k, v]) => [k, v.label, by[k] ?? 0])];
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
  form.addEventListener('submit', (e) => { e.preventDefault(); Object.assign(state, { page: 1, source: form.source.value, q: form.q.value.trim() }); load(); });
  form.addEventListener('reset', () => setTimeout(() => { state.status = ''; form.requestSubmit(); }, 0));
  form.querySelector('[data-act="new"]').addEventListener('click', async () => {
    const v = await openFormModal({
      title: '숙제 만들기', message: ITEMS_HELP,
      fields: [{ name: 'title', label: '제목', required: true }, { name: 'areaCode', label: '영역', type: 'select', options: [['', '선택'], ...Object.entries(AREA_LABEL).map(([k, l]) => [k, l])] }, { name: 'items', label: '문항', type: 'textarea', rows: 10, required: true }],
      submitLabel: '만들기',
    });
    if (!v) return;
    try { const d = await api.post('/api/homework', { title: v.title, areaCode: v.areaCode || null, items: parseItems(v.items) }); refresh(); openHomeworkModal(d.sn, refresh); }
    catch (err) { await confirmModal('실패', err.message, { submitLabel: '확인' }); }
  });
  form.querySelector('[data-act="overdue"]').addEventListener('click', async () => {
    if (!await confirmModal('마감 지남 알림', '마감이 지났는데 제출하지 않은 숙제를 보호자에게 알림톡으로 알립니다. 최근 7일 안에 마감된 건만, 같은 숙제는 한 번만 보내며 수신 거부 보호자는 제외합니다. 이 알림은 09~21시에 자동으로도 발송됩니다.', { danger: false, submitLabel: '지금 발송' })) return;
    try {
      const r = await api.post('/api/homework/overdue/notify', {});
      await confirmModal('발송 결과', `발송 ${r.sent}건 · 제외 ${r.skipped}건(수신 거부·연락처 없음) · 실패 ${r.failed}건${r.sent + r.skipped + r.failed === 0 ? ' — 새로 알릴 건이 없습니다.' : ''}`, { danger: false, submitLabel: '확인' });
    } catch (err) { await confirmModal('발송 실패', err.message, { submitLabel: '확인' }); }
  });

  form.querySelector('[data-act="ai"]').addEventListener('click', async () => {
    let students = [];
    try { students = (await api.get('/api/lms-students', { page: 1, size: 100 })).items.filter((s) => ['TESTED', 'ENROLLED'].includes(s.status)); } catch { /* ignore */ }
    const v = await openFormModal({
      title: 'AI 보충 숙제 생성', message: '학생의 최근 진단서 취약 영역(또는 지정 영역)으로 문항을 생성합니다. 초안을 확인·수정한 뒤 승인해야 배포됩니다.',
      fields: [{ name: 'studentSn', label: '학생', type: 'select', required: true, options: students.map((s) => [String(s.sn), `${s.name} (${s.grade || '-'} · ${s.levelCode ? `레벨 ${s.levelCode}` : '레벨 미정'})`]) },
        { name: 'areaCode', label: '영역', type: 'select', options: [['', '진단 취약 영역 자동'], ...Object.entries(AREA_LABEL).map(([k, l]) => [k, l])] }, { name: 'count', label: '문항 수', type: 'number', value: 5 }],
      submitLabel: '생성 요청',
    });
    if (!v) return;
    try { const d = await api.post('/api/homework/ai', { studentSn: Number(v.studentSn), areaCode: v.areaCode || null, count: Number(v.count) || 5 }); refresh(); openHomeworkModal(d.sn, refresh); }
    catch (err) { await confirmModal('실패', err.message, { submitLabel: '확인' }); }
  });
  async function loadStats() {
    try {
      const s = await api.get('/api/homework/stats');
      renderChips(s.byStatus);
      kpis.innerHTML = `<span class="intake-kpi ${s.toReview ? 'is-warn' : ''}"><small>검토 대기</small><b>${fmt.number(s.toReview)}</b></span><span class="intake-kpi ${s.overdue ? 'is-warn' : ''}"><small>마감 지남</small><b>${fmt.number(s.overdue)}</b></span><span class="intake-kpi ${s.feedbackDraft ? 'is-warn' : ''}"><small>피드백 확정 대기</small><b>${fmt.number(s.feedbackDraft)}</b></span>`;
    } catch (err) { kpis.innerHTML = `<span class="intake-kpi is-warn"><small>${esc(err.message)}</small></span>`; }
  }
  async function load() {
    grid.loading();
    try { const data = await api.get('/api/homework', state); grid.setData(data.items, data); } catch (err) { grid.showMessage(err.message); }
  }
  function refresh() { load(); loadStats(); }
  refresh();
  if (query.sn) openHomeworkModal(Number(query.sn), refresh);
  return () => grid.destroy();
}

function itemsTable(items, showAnswer = true) {
  if (!items?.length) return '<p class="hint">문항이 없습니다. (AI 생성 중이면 잠시 후 다시 여세요)</p>';
  return `<div class="intake-timeline" style="max-height:300px"><table class="score-table"><thead><tr><th>#</th><th>문제</th><th>보기</th>${showAnswer ? '<th>정답</th>' : ''}</tr></thead><tbody>${items.map((i) => `<tr><td>${i.no}</td><td title="${esc(i.question)}" style="white-space:normal">${esc(i.question)}</td><td title="${esc((i.choices || []).join(' / '))}">${esc((i.choices || []).map((c, k) => `${k + 1}. ${c}`).join('  ')) || `<span class="hint">${i.type === 'ESSAY' ? '서술형·논술 (강사 첨삭)' : '주관식'}</span>`}</td>${showAnswer ? `<td>${esc(dash(i.answer))}</td>` : ''}</tr>`).join('')}</tbody></table></div>`;
}

export async function openHomeworkModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="숙제 상세">
      <header class="record-modal__head"><div><h2>숙제 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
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
  let classes = [];
  try { classes = (await api.get('/api/classes', { active: true })); } catch { /* ignore */ }
  async function run(fn) { error.textContent = ''; try { await fn(); render(await api.get(`/api/homework/${sn}`)); onChange(); } catch (err) { error.textContent = err.message; } }
  function render(d) {
    head.querySelector('h2').textContent = `숙제 #${d.sn} · ${d.title}`;
    head.querySelector('p').textContent = `${d.source === 'AI' ? 'AI 보충' : '강사 작성'} · ${AREA_LABEL[d.areaCode] || d.areaCode || '영역 없음'} · ${d.items.length}문항 · ${HW_STATUS[d.status]?.label || d.status}${d.source === 'AI' ? ` · AI ${JOB[d.aiJobStatus] || d.aiJobStatus || '-'}` : ''} · ${kst(d.createdAt)} ${d.createdBy || ''}`;
    const editable = !d.assignments.some((a) => a.status !== 'ASSIGNED');
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>문항 <small>${d.items.length}개</small></h3>
        ${itemsTable(d.items)}
        <div class="intake-modal__row">
          <button type="button" class="btn btn-neutral" data-act="edit" ${editable ? '' : 'disabled title="제출된 답안이 있어 문항을 바꿀 수 없습니다."'}>문항 편집</button>
          ${d.status === 'DRAFT' ? '<button type="button" class="btn btn-primary" data-act="approve">승인</button>' : ''}
          ${d.diagnosisSn ? `<a class="btn btn-neutral" href="#/diagnoses?sn=${d.diagnosisSn}">근거 진단서</a>` : ''}
        </div>
        <h3>배포</h3>
        ${d.status === 'APPROVED' ? `<form class="intake-modal__action" data-form="assign">
          <label>반 전체<select class="select" name="classSn" style="min-width:100%"><option value="">선택 안 함</option>${classes.map((c) => `<option value="${c.sn}">${esc(c.name)} · ${c.members}명</option>`).join('')}</select></label>
          <label>또는 학생 번호 (쉼표 구분)<input class="input" name="studentSns" placeholder="예: 3, 4"></label>
          <label>마감<input class="input" name="dueAt" type="datetime-local"></label>
          <div class="intake-modal__row"><button type="submit" class="btn btn-primary">배포</button></div>
        </form>` : '<p class="hint">승인 후 배포할 수 있습니다.</p>'}
      </section>
      <section class="intake-modal__col">
        <h3>배포 현황 <small>${d.assignments.length}명</small></h3>
        <div class="intake-timeline" style="max-height:560px"><table class="score-table"><thead><tr><th>학생</th><th>반</th><th>상태</th><th>마감</th><th>제출</th><th>점수</th><th>피드백</th><th></th></tr></thead><tbody>
          ${d.assignments.map((a) => `<tr><td>${esc(a.studentName)}</td><td>${esc(dash(a.className))}</td><td>${pillOf(AS_STATUS, a.status)}</td><td>${esc(kst(a.dueAt))}</td><td>${esc(kst(a.submittedAt))}</td><td>${a.score === null || a.score === undefined ? '-' : `${a.score} / ${a.maxScore}`}</td><td>${a.feedbackSn ? esc(FB_STATUS[a.feedbackStatus] || a.feedbackStatus) + (a.feedbackStatus === 'DRAFT' ? ` (AI ${JOB[a.feedbackJobStatus] || '-'})` : '') : '-'}</td><td><button type="button" class="btn btn-neutral" data-assignment="${a.sn}">열기</button></td></tr>`).join('') || '<tr><td colspan="8" class="hint">아직 배포하지 않았습니다.</td></tr>'}
        </tbody></table></div>
      </section>`;
    body.querySelectorAll('a.btn').forEach((a) => a.addEventListener('click', close));
    body.querySelector('[data-act="approve"]')?.addEventListener('click', () => run(() => api.post(`/api/homework/${sn}/approve`, {})));
    body.querySelector('[data-act="edit"]').addEventListener('click', async () => {
      const v = await openFormModal({ title: '문항 편집', message: ITEMS_HELP, fields: [{ name: 'title', label: '제목', required: true, value: d.title }, { name: 'areaCode', label: '영역', type: 'select', value: d.areaCode || '', options: [['', '선택'], ...Object.entries(AREA_LABEL).map(([k, l]) => [k, l])] }, { name: 'items', label: '문항', type: 'textarea', rows: 12, required: true, value: itemsText(d.items) }] });
      if (!v) return;
      run(() => api.put(`/api/homework/${sn}`, { title: v.title, areaCode: v.areaCode || null, items: parseItems(v.items) }));
    });
    body.querySelector('[data-form="assign"]')?.addEventListener('submit', (e) => {
      e.preventDefault();
      const f = e.currentTarget;
      const studentSns = f.studentSns.value.split(',').map((s) => Number(s.trim())).filter((n) => n > 0);
      run(async () => { const r = await api.post(`/api/homework/${sn}/assign`, { classSn: f.classSn.value ? Number(f.classSn.value) : null, studentSns, dueAt: f.dueAt.value || null }); if (!r.assigned) error.textContent = '새로 배포된 학생이 없습니다 (이미 배포됨).'; });
    });
    body.querySelectorAll('[data-assignment]').forEach((b) => b.addEventListener('click', () => openAssignmentModal(Number(b.dataset.assignment), () => run(async () => {}))));
  }
  try { render(await api.get(`/api/homework/${sn}`)); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}

export async function openAssignmentModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="숙제 제출 검토">
      <header class="record-modal__head"><div><h2>제출 검토</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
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
  function render(a) {
    head.querySelector('h2').textContent = `${a.studentName} · ${a.homeworkTitle}`;
    head.querySelector('p').textContent = `${a.className || '반 없음'} · ${AS_STATUS[a.status]?.label || a.status} · 배포 ${kst(a.assignedAt)}${a.dueAt ? ` · 마감 ${kst(a.dueAt)}` : ''}${a.submittedAt ? ` · 제출 ${kst(a.submittedAt)}` : ''}${a.score !== null && a.score !== undefined ? ` · ${a.score} / ${a.maxScore}` : ''}`;
    const ans = Object.fromEntries((a.answers || []).map((x) => [x.no, x]));
    const submitted = a.status !== 'ASSIGNED';
    const done = a.status === 'COMPLETED' || a.feedbackStatus === 'PUBLISHED';
    const canFix = submitted && a.status !== 'COMPLETED';
    const essays = a.items.filter((i) => i.type === 'ESSAY');
    const subFiles = (a.files || []).filter((f) => f.role === 'SUBMISSION');
    const fixFiles = (a.files || []).filter((f) => f.role === 'CORRECTION');
    const fixOf = (type, no) => (a.corrections || []).find((c) => c.targetType === type && Number(c.targetNo) === Number(no));
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>답안 ${submitted ? `<small>자동 채점 ${(a.answers || []).filter((x) => x.correct === true).length} 정답 / ${(a.answers || []).filter((x) => x.correct === false).length} 오답</small>` : '<small>미제출 — 종이 숙제 등은 여기서 대리 입력</small>'}</h3>
        <form data-form="answers">
          <div class="intake-timeline" style="max-height:420px"><table class="score-table"><thead><tr><th>#</th><th>문제</th><th>정답</th><th>답안</th><th>정오</th></tr></thead><tbody>
            ${a.items.map((i) => { const x = ans[i.no] || {}; return `<tr class="${x.correct === true ? 'is-ok' : x.correct === false ? 'is-bad' : ''}"><td>${i.no}</td><td title="${esc(i.question)}" style="white-space:normal">${esc(i.question)}${(i.choices || []).length ? `<br><small class="hint">${esc(i.choices.map((c, k) => `${k + 1}. ${c}`).join('  '))}</small>` : ''}</td><td>${esc(dash(i.answer))}</td><td${i.type === 'ESSAY' ? ' style="white-space:normal"' : ''}>${i.type === 'ESSAY' && submitted ? `<span class="hint">서술형 ${x.answer ? `${String(x.answer).length}자` : '미작성'} — 오른쪽에서 첨삭</span>` : submitted && !done && a.status !== 'ASSIGNED' ? esc(dash(x.answer)) : done ? esc(dash(x.answer)) : `<input class="input" name="ans-${i.no}" value="${esc(x.answer || '')}" style="height:28px;width:110px">`}</td><td>${done || !submitted ? (x.correct === true ? '○' : x.correct === false ? '×' : '-') : `<select class="select" name="ok-${i.no}" style="height:28px;min-width:70px"><option value="" ${x.correct === null || x.correct === undefined ? 'selected' : ''}>-</option><option value="true" ${x.correct === true ? 'selected' : ''}>○</option><option value="false" ${x.correct === false ? 'selected' : ''}>×</option></select>`}</td></tr>`; }).join('')}
          </tbody></table></div>
          ${!submitted ? '<div class="intake-modal__row"><span class="hint">입력 후 제출 처리하면 정답이 있는 문항은 자동 채점됩니다.</span><span class="grow"></span><button type="submit" class="btn btn-primary">제출 처리</button></div>' : ''}
          ${submitted && !done ? `<div class="intake-modal__row"><label class="hint">점수 <input class="input" name="score" type="number" step="0.5" min="0" style="height:28px;width:90px" placeholder="자동"></label><label class="hint">만점 <input class="input" name="maxScore" type="number" step="0.5" min="0" style="height:28px;width:90px" placeholder="${esc(dash(a.maxScore))}"></label><span class="grow"></span><button type="submit" class="btn btn-primary">검토 완료 (정오·점수 저장)</button></div>` : ''}
        </form>
        ${essays.length ? `<div data-essays><h3>서술형·논술 첨삭 <small>${essays.length}문항 · 첨삭본을 고쳐 쓰면 학생에게 지운 말·고쳐 쓴 말이 표시됩니다</small></h3>${essays.map((i) => { const x = ans[i.no] || {}; const c = fixOf('ITEM', i.no); return `
          <form class="hw-correction" data-correction="ITEM" data-no="${i.no}">
            <p class="hw-correction__q"><b>${i.no}.</b> ${esc(i.question)}${i.explanation ? `<small class="hint">채점 기준: ${esc(i.explanation)}</small>` : ''}</p>
            ${x.answer ? `<div class="hw-correction__cols">
              <label>학생 답안<div class="intake-modal__message hw-correction__text">${esc(x.answer)}</div></label>
              <label>첨삭본 ${canFix ? '(학생 답안을 고쳐 쓰세요)' : ''}<textarea class="input hw-correction__text" name="correctedText" rows="6" maxlength="20000" ${canFix ? '' : 'readonly'}>${esc(c?.correctedText ?? x.answer)}</textarea></label>
            </div>
            <p class="hint" style="margin:6px 0 2px">첨삭 표시 미리보기</p><div class="intake-modal__message hw-correction__diff" data-original="${esc(x.answer)}">${correctionDiff(x.answer, c?.correctedText ?? x.answer)}</div>` : '<p class="hint">학생이 이 문항을 작성하지 않았습니다. 코멘트만 남길 수 있습니다.</p>'}
            <label>코멘트<textarea class="input" name="comment" rows="2" maxlength="4000" ${canFix ? '' : 'readonly'} placeholder="잘한 점과 고칠 점을 적어 주세요.">${esc(c?.comment || '')}</textarea></label>
            <div class="intake-modal__row"><label class="hint">문항 점수 <input class="input" name="score" type="number" step="0.5" min="0" value="${c?.score ?? ''}" ${canFix ? '' : 'readonly'} style="height:28px;width:90px"></label>${c ? `<span class="hint">${esc(c.correctedBy || '')} · ${esc(kst(c.correctedAt))}</span>` : ''}<span class="grow"></span>${canFix ? '<button type="submit" class="btn btn-primary">첨삭 저장</button>' : ''}</div>
          </form>`; }).join('')}</div>` : ''}
        <h3>첨부파일 <small>학생 제출 ${subFiles.length}개 · 첨삭 파일 ${fixFiles.length}개</small></h3>
        ${subFiles.length ? subFiles.map((f) => { const c = fixOf('FILE', f.sn); const marked = fixFiles.filter((m) => Number(m.parentSn) === Number(f.sn)); return `
          <form class="hw-correction" data-correction="FILE" data-no="${f.sn}">
            <div class="intake-modal__row" style="margin-top:0"><button type="button" class="btn btn-neutral" data-download="${f.sn}" data-name="${esc(f.fileName)}">내려받기</button><b style="overflow-wrap:anywhere">${esc(f.fileName)}</b><span class="hint">${fileSize(f.sizeBytes)} · ${esc(kst(f.uploadedAt))}</span></div>
            <label>파일 첨삭 코멘트<textarea class="input" name="comment" rows="2" maxlength="4000" ${canFix ? '' : 'readonly'} placeholder="첨부한 답안에 대한 첨삭 내용을 적어 주세요.">${esc(c?.comment || '')}</textarea></label>
            ${marked.map((m) => `<div class="intake-modal__row"><span class="pill pill-done">첨삭 파일</span><button type="button" class="btn btn-neutral" data-download="${m.sn}" data-name="${esc(m.fileName)}">내려받기</button><span style="overflow-wrap:anywhere">${esc(m.fileName)}</span><span class="hint">${fileSize(m.sizeBytes)} · ${esc(m.uploadedBy || '')}</span>${canFix ? `<button type="button" class="btn btn-neutral" data-file-delete="${m.sn}">삭제</button>` : ''}</div>`).join('')}
            ${canFix ? `<div class="intake-modal__row"><label class="hint">첨삭한 파일 올리기 <input type="file" name="file" data-parent="${f.sn}"></label><span class="grow"></span><button type="submit" class="btn btn-primary">코멘트 저장</button></div>` : ''}
          </form>`; }).join('') : `<p class="hint">${submitted ? '학생이 첨부한 파일이 없습니다.' : '제출 전입니다.'}</p>`}
        ${fixFiles.filter((m) => !m.parentSn).map((m) => `<div class="intake-modal__row"><span class="pill pill-done">강사 파일</span><button type="button" class="btn btn-neutral" data-download="${m.sn}" data-name="${esc(m.fileName)}">내려받기</button><span>${esc(m.fileName)}</span>${canFix ? `<button type="button" class="btn btn-neutral" data-file-delete="${m.sn}">삭제</button>` : ''}</div>`).join('')}
        ${canFix ? '<div class="intake-modal__row"><label class="hint">학생에게 보낼 파일 추가 (첨삭본·참고 자료) <input type="file" data-parent=""></label></div>' : ''}
      </section>
      <section class="intake-modal__col">
        <h3>오답 피드백 <small>${a.feedbackSn ? `${FB_STATUS[a.feedbackStatus] || a.feedbackStatus} · AI ${JOB[a.feedbackJobStatus] || '-'}` : '없음'}</small></h3>
        ${a.feedbackDraft ? `<p class="hint" style="margin:0 0 4px">AI 초안</p><p class="intake-modal__message" style="max-height:160px;overflow:auto">${esc(a.feedbackDraft)}</p>` : ''}
        <form class="intake-modal__action" data-form="fb">
          <label>확정 문구 (학생·학부모에게 보일 내용)<textarea class="input" name="finalText" rows="7" maxlength="4000" ${done ? 'readonly' : ''} placeholder="${a.feedbackDraft ? '비워 두면 AI 초안을 그대로 확정합니다.' : '직접 작성하거나 AI 초안을 먼저 요청하세요.'}">${esc(a.feedbackFinal || '')}</textarea></label>
          ${done ? `<p class="hint">${esc(a.feedbackReviewedBy || '')} 가 발행했습니다.</p>` : `<div class="intake-modal__row">
            <button type="button" class="btn btn-neutral" data-act="ai-fb" ${submitted ? '' : 'disabled'}>AI 초안 요청</button>
            <span class="grow"></span>
            <button type="button" class="btn btn-neutral" data-act="fb-save" ${submitted ? '' : 'disabled'}>확정 저장</button>
            <button type="button" class="btn btn-primary" data-act="fb-publish" ${submitted ? '' : 'disabled'}>발행 (완료 처리)</button>
          </div>`}
        </form>
      </section>`;
    // 서술형 첨삭은 분량이 많아 오른쪽 열 맨 위로 옮긴다(왼쪽: 답안·첨부파일, 오른쪽: 첨삭·피드백).
    const essayBlock = body.querySelector('[data-essays]');
    if (essayBlock) body.querySelectorAll('.intake-modal__col')[1].prepend(essayBlock);
    body.querySelector('[data-form="answers"]').addEventListener('submit', (e) => {
      e.preventDefault();
      const f = e.currentTarget;
      if (!submitted) {
        const answers = a.items.map((i) => ({ no: i.no, answer: f.elements[`ans-${i.no}`].value.trim() }));
        run(() => api.post(`/api/homework/assignments/${sn}/submit`, { answers }));
      } else {
        const corrects = {};
        a.items.forEach((i) => { const v = f.elements[`ok-${i.no}`]?.value; if (v) corrects[i.no] = v === 'true'; });
        run(() => api.post(`/api/homework/assignments/${sn}/review`, { corrects, score: f.elements.score?.value || null, maxScore: f.elements.maxScore?.value || null }));
      }
    });
    // 첨삭: 서술형 답안(ITEM)과 첨부파일(FILE)마다 따로 저장한다.
    body.querySelectorAll('[data-correction]').forEach((f) => {
      const diff = f.querySelector('.hw-correction__diff');
      f.elements.correctedText?.addEventListener('input', (e) => { diff.innerHTML = correctionDiff(diff.dataset.original, e.target.value); });
      f.addEventListener('submit', (e) => {
        e.preventDefault();
        const original = diff?.dataset.original;
        const text = f.elements.correctedText?.value.trim() || '';
        run(() => api.put(`/api/homework/assignments/${sn}/corrections`, { targetType: f.dataset.correction, targetNo: Number(f.dataset.no),
          correctedText: text && text !== String(original || '').trim() ? text : null, comment: f.elements.comment.value.trim() || null, score: f.elements.score?.value || null }));
      });
    });
    body.querySelectorAll('[data-download]').forEach((b) => b.addEventListener('click', async () => {
      error.textContent = '';
      try { await api.download(`/api/homework/assignments/${sn}/files/${b.dataset.download}`, b.dataset.name); } catch (err) { error.textContent = err.message; }
    }));
    body.querySelectorAll('input[type=file][data-parent]').forEach((input) => input.addEventListener('change', () => {
      if (!input.files[0]) return;
      if (input.files[0].size > 10 * 1024 * 1024) { error.textContent = '파일은 10MB 이하만 올릴 수 있습니다.'; input.value = ''; return; }
      const fd = new FormData(); fd.append('file', input.files[0]); if (input.dataset.parent) fd.append('parentSn', input.dataset.parent);
      run(() => api.form('POST', `/api/homework/assignments/${sn}/files`, fd));
    }));
    body.querySelectorAll('[data-file-delete]').forEach((b) => b.addEventListener('click', async () => {
      if (!await confirmModal('첨삭 파일 삭제', '이 첨삭 파일을 지웁니다.', { submitLabel: '삭제' })) return;
      run(() => api.del(`/api/homework/assignments/${sn}/files/${b.dataset.fileDelete}`));
    }));
    body.querySelector('[data-act="ai-fb"]')?.addEventListener('click', () => run(() => api.post(`/api/homework/assignments/${sn}/feedback`, {})));
    body.querySelector('[data-act="fb-save"]')?.addEventListener('click', () => run(() => api.put(`/api/homework/assignments/${sn}/feedback`, { finalText: body.querySelector('[name=finalText]').value.trim(), publish: false })));
    body.querySelector('[data-act="fb-publish"]')?.addEventListener('click', async () => {
      if (!await confirmModal('피드백 발행', '학생·학부모가 볼 수 있게 발행하고 이 숙제를 완료 처리합니다.', { danger: false, submitLabel: '발행' })) return;
      run(() => api.put(`/api/homework/assignments/${sn}/feedback`, { finalText: body.querySelector('[name=finalText]').value.trim(), publish: true }));
    });
  }
  try { render(await api.get(`/api/homework/assignments/${sn}`)); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}

/** 제출 검토 목록 (강사 첫 화면용). Route: #/homework-review */
export function renderHomeworkReview(view, query = {}) {
  const state = { page: 1, status: query.status || 'SUBMITTED', classSn: '' };
  view.innerHTML = `
    <div class="page-head"><div><h1>숙제 제출 검토</h1><p>제출된 답안과 첨부파일을 채점·첨삭하고 오답 피드백을 확정합니다.</p></div><div class="intake-kpis"></div></div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group"></div>
        <select class="select" name="classSn"><option value="">반 전체</option></select>
        <span class="grow"></span><a class="btn btn-neutral" href="#/homework">숙제 목록</a>
      </form>
      <div id="grid"></div>
    </div>`;
  const form = view.querySelector('form');
  const chips = view.querySelector('.chips');
  api.get('/api/classes').then((cs) => { form.classSn.innerHTML += cs.map((c) => `<option value="${c.sn}">${esc(c.name)}</option>`).join(''); }).catch(() => {});
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '학생', field: 'studentName', minWidth: 100, cellClass: 'cell-link' },
      { headerName: '반', field: 'className', minWidth: 140, valueFormatter: (p) => dash(p.value) },
      { headerName: '숙제', field: 'homeworkTitle', minWidth: 240 },
      { headerName: '상태', field: 'status', minWidth: 90, cellRenderer: (p) => pillOf(AS_STATUS, p.value) },
      { headerName: '배포', field: 'assignedAt', minWidth: 140, valueFormatter: (p) => kst(p.value) },
      { headerName: '마감', field: 'dueAt', minWidth: 140, valueFormatter: (p) => kst(p.value) },
      { headerName: '제출', field: 'submittedAt', minWidth: 140, valueFormatter: (p) => kst(p.value) },
      { headerName: '점수', field: 'score', minWidth: 90, valueFormatter: (p) => (p.value === null || p.value === undefined ? '-' : `${p.value} / ${p.data.maxScore}`) },
      { headerName: '피드백', field: 'feedbackStatus', minWidth: 100, valueFormatter: (p) => (p.data.feedbackSn ? FB_STATUS[p.value] || p.value : '-') },
    ],
    onRowClicked: (row) => openAssignmentModal(row.sn, load),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => { state.page = Math.floor(((state.page - 1) * state.size) / size) + 1; state.size = size; load(); },
  });
  state.size = grid.pageSize;
  const renderChips = () => { chips.innerHTML = [['', '전체'], ...Object.entries(AS_STATUS).map(([k, v]) => [k, v.label])].map(([v, l]) => `<button type="button" class="chip ${state.status === v ? 'active' : ''}" data-status="${v}">${l}</button>`).join(''); };
  renderChips();
  chips.addEventListener('click', (e) => { const b = e.target.closest('[data-status]'); if (!b) return; state.status = b.dataset.status; state.page = 1; renderChips(); load(); });
  form.classSn.addEventListener('change', () => { state.classSn = form.classSn.value; state.page = 1; load(); });
  async function load() {
    grid.loading();
    try { const data = await api.get('/api/homework/assignments', state); grid.setData(data.items, data); } catch (err) { grid.showMessage(err.message); }
  }
  load();
  return () => grid.destroy();
}
