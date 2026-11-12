// 진단서 · 반 배정 (HX-005 후반부). Route: #/diagnoses[?sn=]
// 채점 결과(영역 점수·레벨)는 코드가 산출, 설명 문구는 AI 큐가 작성, 반 배정은 규칙 권장 → 대표(OWNER) 확정.
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { areaTable, isOwner, kst, pill } from './levelTests.js';
import { printHtml } from '../print.js';
import { studentIdentityHtml, studentIdentityText } from '../studentIdentity.js';

const DIAG_STATUS = { DRAFT: { label: '초안', pill: 'pill-reserved' }, CONFIRMED: { label: '확정', pill: 'pill-done' } };
const JOB = { QUEUED: '대기', RUNNING: '생성중', SUCCEEDED: '완료', FAILED: '실패', DEAD: '중단' };
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));
const num = (v) => (v === null || v === undefined ? '-' : Number(v).toLocaleString('ko-KR', { maximumFractionDigits: 2 }));

export function renderDiagnoses(view, query = {}) {
  const state = { page: 1, status: '', q: '' };
  view.innerHTML = `
    <div class="page-head">
      <div><h1>진단서 · 반 배정</h1><p>레벨테스트 채점 결과로 만들어진 진단서입니다. 수치는 채점 규칙이, 설명 문구는 AI 가 작성하며 반 배정은 대표가 확정합니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="상태 필터"></div>
        <input class="input grow" name="q" placeholder="학생 이름" aria-label="검색어">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
        <button class="btn btn-neutral" type="button" data-act="classes">반 목록</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '생성일시', field: 'createdAt', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '학생 · 온라인 아이디', field: 'studentName', minWidth: 210, cellClass: 'cell-link', cellRenderer: (p) => studentIdentityHtml(p.value, p.data.onlineId), valueFormatter: (p) => studentIdentityText(p.value, p.data.onlineId) },
      { headerName: '학년', field: 'studentGrade', minWidth: 80, valueFormatter: (p) => dash(p.value) },
      { headerName: '점수', field: 'totalScore', minWidth: 110, valueFormatter: (p) => (p.value === null || p.value === undefined ? '-' : `${num(p.value)} / ${num(p.data.maxScore)}`) },
      { headerName: '권장 레벨', field: 'recommendLevel', minWidth: 100, valueFormatter: (p) => dash(p.value) },
      { headerName: '권장 반', field: 'recommendClassName', minWidth: 130, valueFormatter: (p) => dash(p.value) },
      { headerName: 'AI 문구', field: 'aiJobStatus', minWidth: 100, valueFormatter: (p) => (p.data.summaryText ? '있음' : JOB[p.value] || dash(p.value)) },
      { headerName: '상태', field: 'status', minWidth: 100, cellRenderer: (p) => pill(DIAG_STATUS, p.value) },
      { headerName: '확정 반', field: 'confirmedClassName', minWidth: 130, valueFormatter: (p) => dash(p.value) },
      { headerName: '확정', field: 'confirmedAt', minWidth: 150, valueFormatter: (p) => (p.value ? `${kst(p.value)} · ${p.data.confirmedBy}` : '-') },
    ],
    onRowClicked: (row) => openDiagnosisModal(row.sn, refresh),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => { state.page = Math.floor(((state.page - 1) * state.size) / size) + 1; state.size = size; load(); },
  });
  state.size = grid.pageSize;

  function renderChips(by = {}) {
    const total = Object.values(by).reduce((a, b) => a + Number(b || 0), 0);
    const items = [['', '전체', total], ...Object.entries(DIAG_STATUS).map(([k, v]) => [k, v.label, by[k] ?? 0])];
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
  form.addEventListener('submit', (e) => { e.preventDefault(); Object.assign(state, { page: 1, q: form.q.value.trim() }); load(); });
  form.addEventListener('reset', () => setTimeout(() => { state.status = ''; form.requestSubmit(); }, 0));
  form.querySelector('[data-act="classes"]').addEventListener('click', () => openClassesModal());

  async function loadStats() {
    try {
      const s = await api.get('/api/diagnoses/stats');
      renderChips(s.byStatus);
      kpis.innerHTML = `<span class="intake-kpi ${s.byStatus.DRAFT > 0 ? 'is-warn' : ''}"><small>확정 대기</small><b>${fmt.number(s.byStatus.DRAFT)}</b></span>`
        + `<span class="intake-kpi"><small>AI 문구 대기</small><b>${fmt.number(s.awaitingSummary)}</b></span>`
        + `<span class="intake-kpi ${s.noClass > 0 ? 'is-warn' : ''}"><small>권장 반 없음</small><b>${fmt.number(s.noClass)}</b></span>`;
    } catch (err) { kpis.innerHTML = `<span class="intake-kpi is-warn"><small>${esc(err.message)}</small></span>`; }
  }
  async function load() {
    grid.loading();
    try { const data = await api.get('/api/diagnoses', state); grid.setData(data.items, data); }
    catch (err) { grid.showMessage(err.status === 403 ? '상담실장·대표 역할만 볼 수 있습니다.' : err.message); }
  }
  function refresh() { load(); loadStats(); }
  refresh();
  if (query.sn) openDiagnosisModal(Number(query.sn), refresh);
  return () => grid.destroy();
}

async function classesList() {
  try { return await api.get('/api/classes'); } catch { return []; }
}

export async function openDiagnosisModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="진단서">
      <header class="record-modal__head"><div><h2>진단서 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body intake-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><button type="button" class="btn btn-neutral" data-act="print" disabled>인쇄 · PDF 저장</button><button type="button" class="btn btn-neutral" data-close>닫기</button></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  wrap.querySelector('.record-modal__close').focus();
  const body = wrap.querySelector('.intake-modal__body');
  const head = wrap.querySelector('.record-modal__head p');
  let current = null;
  const printBtn = wrap.querySelector('[data-act="print"]');
  // 화면에 보이는 문구(저장 전 수정분 포함)를 그대로 출력한다.
  printBtn.addEventListener('click', () => { if (current) printDiagnosis({ ...current, summaryText: body.querySelector('[name=summaryText]')?.value ?? current.summaryText }); });
  const error = wrap.querySelector('.form-error');
  const owner = await isOwner();
  let rule = null;
  try { rule = await api.get('/api/level-tests/rule'); } catch { /* defaults below */ }
  const levels = (rule?.levelBands || [{ level: 'A' }, { level: 'B' }, { level: 'C' }]).map((b) => b.level);

  async function run(fn) {
    error.textContent = '';
    try { render(await fn(), await classesList()); onChange(); } catch (err) { error.textContent = err.message; }
  }
  function render(d, classes) {
    current = d;
    printBtn.disabled = false;
    const draft = d.status === 'DRAFT';
    head.textContent = `${studentIdentityText(d.studentName, d.onlineId)} · ${d.studentGrade || ''} · ${kst(d.createdAt)} 생성 · ${DIAG_STATUS[d.status]?.label || d.status}`;
    const weak = (d.weakAreas || []).filter((w) => w.level && w.level !== 'A').map((w) => `${w.label || w.area} ${num(w.pct)}%`);
    const fields = [['학생', `${studentIdentityText(d.studentName, d.onlineId)} (#${d.studentSn}${d.studentSchool ? ` · ${d.studentSchool}` : ''}${d.studentGrade ? ` · ${d.studentGrade}` : ''})`], ['학생 상태', `${d.studentStatus}${d.studentLevel ? ` · 레벨 ${d.studentLevel}` : ''}`],
      ['총점', d.totalScore === null || d.totalScore === undefined ? '-' : `${num(d.totalScore)} / ${num(d.maxScore)} (${num(d.maxScore ? d.totalScore * 100 / d.maxScore : 0)}%)`], ['채점', d.scoredAt ? `${kst(d.scoredAt)} · ${d.scoredBy}` : '-'],
      ['권장 레벨', dash(d.recommendLevel)], ['권장 반', d.recommendClassName ? `${d.recommendClassName} (#${d.recommendClassSn})` : '없음 (조건에 맞는 반 없음)'], ['취약 영역', weak.length ? weak.join(', ') : '없음'],
      ['확정', d.confirmedAt ? `${kst(d.confirmedAt)} · ${d.confirmedBy}` : '-'], ['확정 반', d.confirmedClassName ? `${d.confirmedClassName} (#${d.confirmedClassSn})` : '-']];
    const active = classes.filter((c) => c.status === 'ACTIVE');
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>진단 요약</h3>
        <dl class="record-modal__fields intake-modal__fields">${fields.map(([k, v]) => `<dt>${esc(k)}</dt><dd title="${esc(v)}">${esc(v)}</dd>`).join('')}</dl>
        <h3>영역별 점수</h3>
        ${areaTable(d.areaScores)}
        <div class="intake-modal__row">${d.attemptSn ? `<a class="btn btn-neutral" href="#/level-tests?sn=${d.attemptSn}">응시 상세</a>` : ''}</div>
      </section>
      <section class="intake-modal__col">
        <h3>설명 문구 <small>AI ${JOB[d.aiJobStatus] || dash(d.aiJobStatus)}${d.aiJobError ? ` · ${esc(d.aiJobError)}` : ''}</small></h3>
        <form class="intake-modal__action" data-form="summary">
          <textarea class="input" name="summaryText" rows="7" maxlength="4000" ${draft ? '' : 'readonly'} placeholder="${d.aiJobStatus === 'QUEUED' || d.aiJobStatus === 'RUNNING' ? 'AI 가 설명 문구를 작성하는 중입니다. 잠시 후 다시 열어 보세요.' : '설명 문구가 없습니다. 다시 생성하거나 직접 작성하세요.'}" style="height:auto;padding:8px 12px;line-height:1.5">${esc(d.summaryText || '')}</textarea>
          ${draft ? '<div class="intake-modal__row"><button type="submit" class="btn btn-primary">문구 저장</button><button type="button" class="btn btn-neutral" data-act="regen">AI 다시 생성</button></div>' : ''}
        </form>
        <h3>반 배정 확정 <small>${owner ? '대표 권한' : '대표(OWNER)만 확정할 수 있습니다'}</small></h3>
        ${draft ? `<form class="intake-modal__action" data-form="confirm">
          <label>확정 레벨<select class="select" name="level">${levels.map((l) => `<option value="${esc(l)}" ${l === d.recommendLevel ? 'selected' : ''}>${esc(l)}</option>`).join('')}</select></label>
          <label>반<select class="select" name="classSn" style="min-width:100%"><option value="">레벨만 확정 (반은 추후)</option>${active.map((c) => `<option value="${c.sn}" ${c.sn === d.recommendClassSn ? 'selected' : ''}>${esc(c.name)} · 레벨 ${esc(c.levelCode || '-')} · ${c.members}${c.capacity ? `/${c.capacity}` : ''}명${c.sn === d.recommendClassSn ? ' (권장)' : ''}</option>`).join('')}</select></label>
          <div class="intake-modal__row"><button type="submit" class="btn btn-primary" ${owner ? '' : 'disabled'}>확정</button><button type="button" class="btn btn-neutral" data-act="new-class" ${owner ? '' : 'disabled'}>반 추가</button></div>
          <p class="hint">확정하면 학생의 레벨·반이 갱신되고 반 배정 이력(lms_class_student)이 남습니다. 반을 고르면 학생 상태가 재원(ENROLLED)으로 바뀝니다.</p>
        </form>` : `<p class="intake-modal__message">${esc(d.confirmedAt ? `${kst(d.confirmedAt)} 에 ${d.confirmedBy} 가 레벨 ${d.recommendLevel}${d.confirmedClassName ? `, ${d.confirmedClassName} 반` : ''} 으로 확정했습니다.` : '')}</p>`}
      </section>`;
    body.querySelector('[data-form="summary"]').addEventListener('submit', (e) => { e.preventDefault(); run(() => api.put(`/api/diagnoses/${sn}/summary`, { summaryText: e.currentTarget.summaryText.value.trim() })); });
    body.querySelector('[data-act="regen"]')?.addEventListener('click', () => run(() => api.post(`/api/diagnoses/${sn}/regenerate`, {})));
    body.querySelector('[data-form="confirm"]')?.addEventListener('submit', async (e) => {
      e.preventDefault();
      const f = e.currentTarget;
      const cls = f.classSn.value ? active.find((c) => String(c.sn) === f.classSn.value) : null;
      if (!await confirmModal('진단 확정', `${d.studentName} 학생을 레벨 ${f.level.value}${cls ? `, ${cls.name} 반` : ' (반 미정)'} 으로 확정합니다. 확정 후에는 수정할 수 없습니다.`, { danger: false, submitLabel: '확정' })) return;
      run(() => api.post(`/api/diagnoses/${sn}/confirm`, { level: f.level.value, classSn: f.classSn.value ? Number(f.classSn.value) : null }));
    });
    body.querySelector('[data-act="new-class"]')?.addEventListener('click', async () => {
      const v = await newClassForm(d.recommendLevel);
      if (!v) return;
      run(async () => { await api.post('/api/classes', v); return api.get(`/api/diagnoses/${sn}`); });
    });
    body.querySelector('a')?.addEventListener('click', close);
  }
  try { render(await api.get(`/api/diagnoses/${sn}`), await classesList()); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}

/** 진단서 출력 (A4 한 장): 학부모 상담 때 건네는 용도라 운영 정보(작업 번호·AI 상태)는 빼고 결과와 설명만 담는다. */
function printDiagnosis(d) {
  const AREA = { GRAMMAR: '문법', VOCAB: '어휘', READING: '독해', LISTENING: '듣기', WRITING: '쓰기', OTHER: '기타' };
  const areas = Object.entries(d.areaScores || {}).filter(([, a]) => Number(a.max) > 0);
  const pctAll = d.maxScore ? Math.round(d.totalScore * 1000 / d.maxScore) / 10 : null;
  const weak = (d.weakAreas || []).filter((w) => w.level && w.level !== 'A').map((w) => w.label || AREA[w.area] || w.area);
  const level = d.status === 'CONFIRMED' ? d.recommendLevel : `${dash(d.recommendLevel)} (권장)`;
  const cls = d.confirmedClassName || (d.recommendClassName ? `${d.recommendClassName} (권장)` : '상담 후 안내');
  const html = `
    <div class="head"><div><h1>레벨테스트 진단서</h1><small>${esc(d.testTitle || '입학 레벨테스트')}</small></div><small>발행 ${new Date().toISOString().slice(0, 10)}</small></div>
    <dl><dt>학생</dt><dd>${esc(d.studentName)}</dd><dt>학교 · 학년</dt><dd>${esc([d.studentSchool, d.studentGrade].filter(Boolean).join(' · ') || '-')}</dd>
        <dt>채점일</dt><dd>${esc(d.scoredAt ? String(d.scoredAt).slice(0, 10) : '-')}</dd><dt>진단 상태</dt><dd>${d.status === 'CONFIRMED' ? '확정' : '초안 (확정 전)'}</dd></dl>
    <div class="tiles">
      <div class="tile"><small>총점</small><div class="big">${d.totalScore === null || d.totalScore === undefined ? '-' : `${num(d.totalScore)}<span style="font-size:11pt;font-weight:500"> / ${num(d.maxScore)}</span>`}</div></div>
      <div class="tile"><small>정답률</small><div class="big">${pctAll === null ? '-' : `${num(pctAll)}%`}</div></div>
      <div class="tile"><small>레벨</small><div class="big">${esc(level)}</div></div>
      <div class="tile"><small>배정 반</small><div style="font-size:11pt;font-weight:700;line-height:1.3;margin-top:3pt">${esc(cls)}</div></div>
    </div>
    <h2>영역별 결과</h2>
    <table><thead><tr><th style="width:60pt">영역</th><th class="num" style="width:70pt">점수</th><th class="num" style="width:54pt">정답률</th><th></th><th style="width:44pt">수준</th></tr></thead><tbody>
      ${areas.map(([k, a]) => `<tr><td>${esc(AREA[k] || k)}</td><td class="num">${num(a.score)} / ${num(a.max)}</td><td class="num">${num(a.pct)}%</td><td><div class="bar"><i style="width:${Math.max(0, Math.min(100, Number(a.pct) || 0))}%"></i></div></td><td>${esc(dash(a.level))}</td></tr>`).join('') || '<tr><td colspan="5" class="muted">영역별 점수가 없습니다.</td></tr>'}
    </tbody></table>
    <h2>보완이 필요한 영역</h2>
    <p>${weak.length ? esc(weak.join(', ')) : '<span class="muted">전 영역이 고르게 우수합니다.</span>'}</p>
    <h2>진단 설명</h2>
    <p>${d.summaryText ? esc(d.summaryText) : '<span class="muted">작성된 설명이 없습니다.</span>'}</p>
    <div class="sign"><div>상담일 <span>&nbsp;</span></div><div>담당 <span>&nbsp;</span></div></div>
    <footer>점수와 수준은 학원 채점 기준으로 계산한 값이며, 설명 문구는 담당자가 확인한 내용입니다.</footer>`;
  printHtml(`진단서_${d.studentName}`, html);
}

async function newClassForm(level = '') {
  const v = await openFormModal({
    title: '반 추가',
    fields: [
      { name: 'name', label: '반 이름', required: true, placeholder: '예: 중2 B반 (월수금)' },
      { name: 'levelCode', label: '레벨', value: level || '' },
      { name: 'teacherUserid', label: '담당 강사 ID', placeholder: 'wiz_admin 아이디' },
      { name: 'weekdays', label: '요일', placeholder: 'MON,WED,FRI' },
      { name: 'startTime', label: '시작', type: 'time' },
      { name: 'endTime', label: '종료', type: 'time' },
      { name: 'capacity', label: '정원', type: 'number' },
    ],
  });
  if (!v) return null;
  return { ...v, capacity: v.capacity ? Number(v.capacity) : null };
}

export async function openClassesModal() {
  const owner = await isOwner();
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="반 목록">
      <header class="record-modal__head"><div><h2>반 목록</h2><p>반 배정 확정에 쓰는 반입니다. 출석부·수업 운영은 4단계에서 확장합니다.</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p>${owner ? '<button type="button" class="btn btn-primary" data-act="new">반 추가</button>' : ''}<button type="button" class="btn btn-neutral" data-close>닫기</button></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  const body = wrap.querySelector('.record-modal__body');
  const error = wrap.querySelector('.form-error');
  async function render() {
    const classes = await classesList();
    body.innerHTML = `<div class="intake-timeline" style="max-height:60vh"><table class="score-table"><thead><tr><th>#</th><th>반</th><th>레벨</th><th>강사</th><th>요일</th><th>시간</th><th>인원</th><th>상태</th>${owner ? '<th></th>' : ''}</tr></thead><tbody>
      ${classes.map((c) => `<tr><td>${c.sn}</td><td>${esc(c.name)}</td><td>${esc(dash(c.levelCode))}</td><td>${esc(c.teacherName || c.teacherUserid || '-')}</td><td>${esc(c.weekdays || '-')}</td><td>${c.startTime ? `${String(c.startTime).slice(0, 5)}~${String(c.endTime || '').slice(0, 5)}` : '-'}</td><td>${c.members}${c.capacity ? ` / ${c.capacity}` : ''}</td><td>${c.status === 'ACTIVE' ? '<span class="pill pill-done">운영</span>' : '<span class="pill pill-cancelled">종료</span>'}</td>${owner ? `<td><button type="button" class="btn btn-neutral" data-toggle="${c.sn}" data-next="${c.status === 'ACTIVE' ? 'CLOSED' : 'ACTIVE'}">${c.status === 'ACTIVE' ? '종료' : '재개'}</button></td>` : ''}</tr>`).join('') || `<tr><td colspan="9" class="hint">등록된 반이 없습니다.${owner ? ' "반 추가" 로 만드세요.' : ''}</td></tr>`}
    </tbody></table></div>`;
    body.querySelectorAll('[data-toggle]').forEach((b) => b.addEventListener('click', async () => {
      error.textContent = '';
      try { await api.patch(`/api/classes/${b.dataset.toggle}/status`, { status: b.dataset.next }); await render(); } catch (err) { error.textContent = err.message; }
    }));
  }
  wrap.querySelector('[data-act="new"]')?.addEventListener('click', async () => {
    const v = await newClassForm();
    if (!v) return;
    error.textContent = '';
    try { await api.post('/api/classes', v); await render(); } catch (err) { error.textContent = err.message; }
  });
  try { await render(); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}
