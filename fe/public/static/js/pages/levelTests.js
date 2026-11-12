// 레벨테스트 응시 관리 (HX-005 후반부). Route: #/level-tests
// 응시 목록(발급·응시중·제출·채점) → 상세 모달(문항별 응답·정답, 영역 점수, 채점/재채점) · 레벨테스트 정의 모달(레거시 시험을 문항 소스로 등록)
import { api, auth } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { studentIdentityHtml, studentIdentityText } from '../studentIdentity.js';

export const ATTEMPT_STATUS = {
  ISSUED: { label: '발급', pill: 'pill-received' },
  IN_PROGRESS: { label: '응시중', pill: 'pill-contacted' },
  SUBMITTED: { label: '제출', pill: 'pill-reserved' },
  SCORED: { label: '채점완료', pill: 'pill-done' },
};
export const pill = (map, s) => `<span class="pill ${map[s]?.pill || 'pill-cancelled'}">${esc(map[s]?.label || s || '-')}</span>`;
export const kst = (v) => (v ? fmt.datetime(String(v).replace('T', ' ')) : '-');
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));
const num = (v) => (v === null || v === undefined ? '-' : Number(v).toLocaleString('ko-KR', { maximumFractionDigits: 2 }));

export async function copyText(text) {
  try { await navigator.clipboard.writeText(text); return true; } catch { return false; }
}
/** 링크를 복사하고, 클립보드가 막혀 있으면 모달에 보여 준다. */
export async function shareLink(url, title = '응시 링크') {
  if (await copyText(url)) { await confirmModal(`${title} 복사됨`, url, { danger: false, submitLabel: '확인' }); return; }
  await openFormModal({ title, message: '아래 링크를 복사해 보호자에게 전달하세요.', fields: [{ name: 'url', label: 'URL', value: url }], submitLabel: '닫기' });
}

let roleCache = null;
/** 실효 LMS 역할 (lms_staff_role 오버라이드 반영). 화면 가드용이며 권한은 BE 가 검사한다. */
export async function myRole() {
  if (roleCache) return roleCache;
  try { roleCache = (await api.get('/api/roles/me')).role || null; } catch { roleCache = null; }
  if (!roleCache) roleCache = auth.user?.usertype === 'SA' || auth.user?.usertype === 'SC' ? 'OWNER' : auth.user?.usertype === 'SB' ? 'COUNSELOR' : 'TEACHER';
  return roleCache;
}
export const isOwner = async () => (await myRole()) === 'OWNER';

/** 영역별 점수 표 (+ 막대). areaScores = {GRAMMAR:{score,max,pct,level}} */
export function areaTable(areaScores, labels = {}) {
  const entries = Object.entries(areaScores || {}).filter(([, v]) => v && Number(v.max) > 0);
  if (!entries.length) return '<p class="hint">영역 점수가 없습니다.</p>';
  return `<table class="score-table"><thead><tr><th>영역</th><th>점수</th><th>정답률</th><th>레벨</th></tr></thead><tbody>${entries.map(([k, v]) =>
    `<tr><td>${esc(labels[k] || AREA_LABEL[k] || k)}</td><td class="num">${num(v.score)} / ${num(v.max)}</td><td><div class="bar" title="${num(v.pct)}%"><i style="width:${Math.max(0, Math.min(100, Number(v.pct) || 0))}%"></i><span>${num(v.pct)}%</span></div></td><td>${esc(dash(v.level))}</td></tr>`).join('')}</tbody></table>`;
}
export const AREA_LABEL = { GRAMMAR: '문법', VOCAB: '어휘', READING: '독해', LISTENING: '듣기', WRITING: '쓰기', OTHER: '기타' };

export function renderLevelTests(view, query = {}) {
  const state = { page: 1, status: '', q: '' };
  view.innerHTML = `
    <div class="page-head">
      <div><h1>레벨테스트 응시</h1><p>접수 화면에서 발급한 응시 링크의 진행 상황입니다. 제출된 응시는 자동으로 채점되어 진단서 초안이 만들어집니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="상태 필터"></div>
        <input class="input grow" name="q" placeholder="학생 이름 · 시험명" aria-label="검색어">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
        <button class="btn btn-neutral" type="button" data-act="tests">레벨테스트 정의</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '발급일시', field: 'createdAt', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '학생 · 온라인 아이디', field: 'studentName', minWidth: 210, cellClass: 'cell-link', cellRenderer: (p) => studentIdentityHtml(p.value, p.data.onlineId), valueFormatter: (p) => studentIdentityText(p.value, p.data.onlineId) },
      { headerName: '학년', field: 'studentGrade', minWidth: 80, valueFormatter: (p) => dash(p.value) },
      { headerName: '시험', field: 'testTitle', minWidth: 180 },
      { headerName: '상태', field: 'status', minWidth: 110, cellRenderer: (p) => pill(ATTEMPT_STATUS, p.value) },
      { headerName: '응답', field: 'answeredCount', minWidth: 80, valueFormatter: (p) => `${p.value ?? 0}` },
      { headerName: '시작', field: 'startedAt', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '제출', field: 'submittedAt', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '점수', field: 'totalScore', minWidth: 110, valueFormatter: (p) => (p.value === null || p.value === undefined ? '-' : `${num(p.value)} / ${num(p.data.maxScore)}`) },
      { headerName: '만료', field: 'tokenExpires', minWidth: 150, valueFormatter: (p) => kst(p.value) },
      { headerName: '진단서', field: 'diagnosisSn', minWidth: 90, valueFormatter: (p) => (p.value ? `#${p.value}` : '-') },
    ],
    onRowClicked: (row) => openAttemptModal(row.sn, refresh),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => { state.page = Math.floor(((state.page - 1) * state.size) / size) + 1; state.size = size; load(); },
  });
  state.size = grid.pageSize;

  function renderChips(by = {}) {
    const total = Object.values(by).reduce((a, b) => a + Number(b || 0), 0);
    const items = [['', '전체', total], ...Object.entries(ATTEMPT_STATUS).map(([k, v]) => [k, v.label, by[k] ?? 0])];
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
  form.querySelector('[data-act="tests"]').addEventListener('click', () => openTestsModal());

  async function loadStats() {
    try {
      const s = await api.get('/api/level-tests/stats');
      renderChips(s.byStatus);
      kpis.innerHTML = `<span class="intake-kpi"><small>활성 시험</small><b>${fmt.number(s.activeTests)}</b></span>`
        + `<span class="intake-kpi ${s.byStatus.SUBMITTED > 0 ? 'is-warn' : ''}"><small>채점 대기</small><b>${fmt.number(s.byStatus.SUBMITTED)}</b></span>`
        + `<span class="intake-kpi ${s.expired > 0 ? 'is-warn' : ''}"><small>기한 만료</small><b>${fmt.number(s.expired)}</b></span>`;
      if (!s.activeTests) kpis.innerHTML += '<span class="intake-kpi is-warn"><small>레벨테스트 정의가 없어 링크를 발급할 수 없습니다</small></span>';
    } catch (err) { kpis.innerHTML = `<span class="intake-kpi is-warn"><small>${esc(err.message)}</small></span>`; }
  }
  async function load() {
    grid.loading();
    try { const data = await api.get('/api/level-tests/attempts', state); grid.setData(data.items, data); }
    catch (err) { grid.showMessage(err.status === 403 ? '상담실장·대표 역할만 볼 수 있습니다.' : err.message); }
  }
  function refresh() { load(); loadStats(); }
  refresh();
  if (query.sn) openAttemptModal(Number(query.sn), refresh);
  return () => grid.destroy();
}

// ---------------------------------------------------------------------------

export async function openAttemptModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="응시 상세">
      <header class="record-modal__head"><div><h2>응시 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body intake-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><div class="intake-modal__row" data-actions></div></footer>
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
  const actions = wrap.querySelector('[data-actions]');

  async function run(fn) {
    error.textContent = '';
    try { render(await fn()); onChange(); } catch (err) { error.textContent = err.message; }
  }
  function render(d) {
    head.textContent = `${studentIdentityText(d.studentName, d.onlineId)} · ${d.testTitle} · ${kst(d.createdAt)} 발급`;
    const fields = [['학생', `${studentIdentityText(d.studentName, d.onlineId)} (#${d.studentSn}${d.studentGrade ? ` · ${d.studentGrade}` : ''})`], ['시험', `${d.testTitle} (${d.legacyTestcode})`], ['상태', ATTEMPT_STATUS[d.status]?.label || d.status],
      ['응시 기한', kst(d.tokenExpires)], ['시작', kst(d.startedAt)], ['제출', kst(d.submittedAt)], ['채점', d.scoredAt ? `${kst(d.scoredAt)} · ${d.scoredBy}` : '-'],
      ['총점', d.totalScore === null || d.totalScore === undefined ? '-' : `${num(d.totalScore)} / ${num(d.maxScore)}`], ['진단서', d.diagnosisSn ? `#${d.diagnosisSn}` : '-']];
    const qs = d.questions || [];
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>응시 정보</h3>
        <dl class="record-modal__fields intake-modal__fields">${fields.map(([k, v]) => `<dt>${esc(k)}</dt><dd title="${esc(v)}">${esc(v)}</dd>`).join('')}</dl>
        <div class="intake-modal__row"><input class="input" value="${esc(d.url)}" readonly aria-label="응시 링크" style="flex:1;min-width:0"><button type="button" class="btn btn-neutral" data-act="copy">링크 복사</button></div>
        <h3>영역별 점수</h3>
        ${areaTable(d.areaScores)}
      </section>
      <section class="intake-modal__col">
        <h3>문항별 응답 <small>${qs.filter((q) => q.answer).length} / ${qs.length} 응답</small></h3>
        <div class="intake-timeline score-questions"><table class="score-table"><thead><tr><th>#</th><th>영역</th><th>문항</th><th>응답</th><th>정답</th><th>정오</th></tr></thead><tbody>
          ${qs.map((q) => `<tr class="${q.correct === 'Y' ? 'is-ok' : q.correct === 'N' ? 'is-bad' : ''}"><td>${q.no}</td><td>${esc(q.areaLabel)}</td><td title="${esc(q.title)}">${esc(q.title)}</td><td>${esc(dash(q.answer))}</td><td title="${esc(q.correctAnswer)}">${q.gradable ? esc(q.correctAnswer) : '<span class="hint">정답 없음</span>'}</td><td>${q.correct === 'Y' ? '○' : q.correct === 'N' ? '×' : '-'}</td></tr>`).join('') || '<tr><td colspan="6" class="hint">문항이 없습니다.</td></tr>'}
        </tbody></table></div>
      </section>`;
    body.querySelector('[data-act="copy"]').addEventListener('click', () => shareLink(d.url));
    actions.innerHTML = `${d.diagnosisSn ? `<a class="btn btn-neutral" href="#/diagnoses?sn=${d.diagnosisSn}">진단서 열기</a>` : ''}
      ${d.status === 'SUBMITTED' ? '<button type="button" class="btn btn-primary" data-act="score">채점하기</button>' : ''}
      ${d.status === 'SCORED' ? '<button type="button" class="btn btn-neutral" data-act="score">재채점</button>' : ''}
      <button type="button" class="btn btn-neutral" data-close>닫기</button>`;
    actions.querySelector('[data-act="score"]')?.addEventListener('click', async () => {
      if (d.status === 'SCORED' && !await confirmModal('재채점', '현재 활성 채점 규칙으로 다시 채점하고 진단서 수치와 AI 문구를 갱신합니다. 확정된 진단서는 바뀌지 않습니다.', { danger: false, submitLabel: '재채점' })) return;
      run(() => api.post(`/api/level-tests/attempts/${sn}/score`, {}));
    });
    actions.querySelector('a')?.addEventListener('click', close);
  }
  try { render(await api.get(`/api/level-tests/attempts/${sn}`)); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}

// ---------------------------------------------------------------------------

export async function openTestsModal() {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="레벨테스트 정의">
      <header class="record-modal__head"><div><h2>레벨테스트 정의</h2><p>레거시 시험지(문항 관리)의 문항을 소스로 씁니다. 활성 정의 중 최신 것이 링크 발급에 사용됩니다.</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body intake-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><button type="button" class="btn btn-neutral" data-close>닫기</button></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  const body = wrap.querySelector('.intake-modal__body');
  const error = wrap.querySelector('.form-error');
  const owner = await isOwner();

  async function render() {
    const [tests, sources, rule] = await Promise.all([api.get('/api/level-tests'), api.get('/api/level-tests/sources'), api.get('/api/level-tests/rule').catch(() => null)]);
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>등록된 정의 <small>${tests.length}건</small></h3>
        <div class="intake-timeline"><table class="score-table"><thead><tr><th>#</th><th>제목</th><th>소스</th><th>문항</th><th>시간</th><th>응시</th><th>상태</th>${owner ? '<th></th>' : ''}</tr></thead><tbody>
          ${tests.map((t) => `<tr><td>${t.sn}</td><td>${esc(t.title)}</td><td>${esc(t.legacyTestcode)}</td><td>${t.questionCount}</td><td>${t.durationMin ? `${t.durationMin}분` : '-'}</td><td>${t.attemptCount}</td><td>${t.status === 'ACTIVE' ? '<span class="pill pill-done">활성</span>' : '<span class="pill pill-cancelled">중지</span>'}</td>${owner ? `<td><button type="button" class="btn btn-neutral" data-toggle="${t.sn}" data-next="${t.status === 'ACTIVE' ? 'RETIRED' : 'ACTIVE'}">${t.status === 'ACTIVE' ? '중지' : '활성화'}</button></td>` : ''}</tr>`).join('') || `<tr><td colspan="8" class="hint">아직 정의가 없습니다.${owner ? ' 오른쪽에서 등록하세요.' : ' 대표(OWNER)가 등록해야 합니다.'}</td></tr>`}
        </tbody></table></div>
        <h3>채점 규칙 <small>LEVEL_TEST_SCORING${rule?.ruleVersion ? ` v${rule.ruleVersion}` : ' (기본값)'}</small></h3>
        <p class="intake-modal__message">${rule ? esc(`영역 ${(rule.areas || []).join(', ')} · 문항당 ${rule.pointsPerItem ?? 1}점 · 레벨 ${(rule.levelBands || []).map((b) => `${b.level}≥${b.minPct}%`).join(', ')}`) : '규칙을 불러오지 못했습니다.'}</p>
        <p class="hint">규칙 변경은 룰 관리(/api/rules, kind SCORING_RULE)에서 새 버전을 활성화합니다. 정답은 문항 관리(서술형 문항·시험지별 문항)의 정답을 그대로 씁니다.</p>
      </section>
      <section class="intake-modal__col">
        <h3>새 정의 등록</h3>
        ${owner ? `<form class="intake-modal__action" data-form="new">
          <label>문항 소스 (레거시 시험지) <span class="req">*</span>
            <select class="select" name="legacyTestcode" required style="min-width:100%"><option value="">선택</option>${sources.map((s) => `<option value="${esc(s.testcode)}" data-title="${esc(s.testname)}" data-duration="${esc(s.durationMin || '')}">${esc(s.testname)} · ${s.questionCount}문항 · ${esc(s.areas || '')} (${esc(s.testcode)})</option>`).join('')}</select></label>
          <label>제목 <span class="req">*</span><input class="input" name="title" maxlength="100" required placeholder="예: 2026 상반기 입학 레벨테스트"></label>
          <label>제한 시간(분)<input class="input" name="durationMin" type="number" min="5" max="180" placeholder="비우면 시험지 설정값"></label>
          <div class="intake-modal__row"><button type="submit" class="btn btn-primary">등록</button></div>
        </form>` : '<p class="hint">정의 등록은 대표(OWNER) 권한입니다.</p>'}
      </section>`;
    const f = body.querySelector('[data-form="new"]');
    f?.legacyTestcode.addEventListener('change', () => { const o = f.legacyTestcode.selectedOptions[0]; if (o && !f.title.value) f.title.value = o.dataset.title || ''; if (o && o.dataset.duration && !f.durationMin.value) f.durationMin.value = o.dataset.duration; });
    f?.addEventListener('submit', async (e) => {
      e.preventDefault(); error.textContent = '';
      try { await api.post('/api/level-tests', { title: f.title.value.trim(), legacyTestcode: f.legacyTestcode.value, durationMin: f.durationMin.value ? Number(f.durationMin.value) : null }); await render(); }
      catch (err) { error.textContent = err.message; }
    });
    body.querySelectorAll('[data-toggle]').forEach((b) => b.addEventListener('click', async () => {
      error.textContent = '';
      try { await api.patch(`/api/level-tests/${b.dataset.toggle}/status`, { status: b.dataset.next }); await render(); } catch (err) { error.textContent = err.message; }
    }));
  }
  try { await render(); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}
