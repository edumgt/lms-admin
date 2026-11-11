// AI 작업 큐 모니터 (7단계). Route: #/ai-jobs
// lms_ai_job: 상태·종류별 목록, 요청/결과 JSON, 이벤트 로그, 실패 건 재시도. 어댑터(mock/http) 표시.
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal } from '../modal.js';
import { kst, myRole } from './levelTests.js';

const ST = { QUEUED: { label: '대기', pill: 'pill-received' }, RUNNING: { label: '실행중', pill: 'pill-contacted' }, SUCCEEDED: { label: '성공', pill: 'pill-done' }, FAILED: { label: '실패', pill: 'pill-reserved' }, DEAD: { label: '중단', pill: 'pill-cancelled' } };
const TYPE = { DIAGNOSIS: '진단 문구', HOMEWORK: '보충 숙제', FEEDBACK: '오답 피드백', REPORT: '리포트 문구' };
const REF = { lms_diagnosis: '#/diagnoses?sn=', lms_homework: '#/homework?sn=', lms_report: '#/reports?sn=' };
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));
const pillOf = (map, s) => `<span class="pill ${map[s]?.pill || 'pill-cancelled'}">${esc(map[s]?.label || s || '-')}</span>`;

export function renderAiJobs(view) {
  const state = { status: '', type: '', limit: 200 };
  view.innerHTML = `
    <div class="page-head">
      <div><h1>AI 작업 큐</h1><p>진단 문구·보충 숙제·오답 피드백·리포트 문구 요청의 처리 상태입니다. 수치는 LMS 가 계산하고 AI 는 문구만 씁니다. 실패 건은 재시도할 수 있습니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="상태"></div>
        <select class="select" name="type" aria-label="종류"><option value="">종류 전체</option>${Object.entries(TYPE).map(([k, v]) => `<option value="${k}">${v}</option>`).join('')}</select>
        <span class="grow"></span>
        <button class="btn btn-neutral" type="button" data-act="refresh">새로고침</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => 0),
      { headerName: '#', field: 'sn', minWidth: 70 },
      { headerName: '종류', field: 'job_type', minWidth: 110, valueFormatter: (p) => TYPE[p.value] || p.value, cellClass: 'cell-link' },
      { headerName: '상태', field: 'status', minWidth: 90, cellRenderer: (p) => pillOf(ST, p.value) },
      { headerName: '학생 ID', field: 'student_sn', minWidth: 80, valueFormatter: (p) => dash(p.value) },
      { headerName: '대상', field: 'ref_table', minWidth: 170, valueFormatter: (p) => (p.value ? `${p.value} #${p.data.ref_sn ?? '-'}` : '-') },
      { headerName: '시도', field: 'attempts', minWidth: 80, valueFormatter: (p) => `${p.value} / ${p.data.max_attempts}` },
      { headerName: '요청', field: 'created_at', minWidth: 150, valueFormatter: (p) => `${kst(p.value)} · ${p.data.requested_by || ''}` },
      { headerName: '완료', field: 'finished_at', minWidth: 140, valueFormatter: (p) => kst(p.value) },
      { headerName: '오류', field: 'last_error', minWidth: 260, valueFormatter: (p) => dash(p.value), tooltipField: 'last_error' },
    ],
    onRowClicked: (row) => openJobModal(row.sn, load),
    clientPaging: true,
  });
  const renderChips = (by = {}) => { chips.innerHTML = [['', '전체', Object.values(by).reduce((a, b) => a + Number(b || 0), 0)], ...Object.entries(ST).map(([k, v]) => [k, v.label, by[k] ?? 0])].map(([v, l, c]) => `<button type="button" class="chip ${state.status === v ? 'active' : ''}" data-status="${v}">${l} <b>${fmt.number(c)}</b></button>`).join(''); };
  renderChips();
  let lastStats = {};
  chips.addEventListener('click', (e) => { const b = e.target.closest('[data-status]'); if (!b) return; state.status = b.dataset.status; renderChips(lastStats); load(); });
  form.type.addEventListener('change', () => { state.type = form.type.value; load(); });
  form.querySelector('[data-act="refresh"]').addEventListener('click', load);
  async function load() {
    grid.loading();
    try {
      const [rows, s] = await Promise.all([api.get('/api/ai/jobs', state), api.get('/api/ai/jobs/stats')]);
      const { adapter, ...by } = s; lastStats = by; renderChips(by);
      grid.setData(rows, { page: 1, totalPages: 1, totalItems: rows.length });
      kpis.innerHTML = `<span class="intake-kpi"><small>어댑터</small><b style="font-size:13px">${esc(adapter)}</b></span><span class="intake-kpi ${by.QUEUED || by.RUNNING ? '' : ''}"><small>대기 · 실행</small><b>${fmt.number(by.QUEUED || 0)} · ${fmt.number(by.RUNNING || 0)}</b></span><span class="intake-kpi ${(by.FAILED || 0) + (by.DEAD || 0) ? 'is-warn' : ''}"><small>실패 · 중단</small><b>${fmt.number(by.FAILED || 0)} · ${fmt.number(by.DEAD || 0)}</b></span><span class="intake-kpi"><small>성공</small><b>${fmt.number(by.SUCCEEDED || 0)}</b></span>`;
      if (adapter === 'mock') kpis.innerHTML += '<span class="intake-kpi is-warn"><small>Mock 어댑터: 실제 파이프라인 미연동 (AI_PIPELINE_URL 비어 있음)</small></span>';
    } catch (err) { grid.showMessage(err.message); }
  }
  load();
  return () => grid.destroy();
}

export async function openJobModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="AI 작업">
      <header class="record-modal__head"><div><h2>AI 작업 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body intake-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><div class="intake-modal__row" data-actions></div></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  const body = wrap.querySelector('.intake-modal__body');
  const head = wrap.querySelector('.record-modal__head');
  const error = wrap.querySelector('.form-error');
  const actions = wrap.querySelector('[data-actions]');
  const role = await myRole();
  async function render() {
    const d = await api.get(`/api/ai/jobs/${sn}`);
    head.querySelector('h2').textContent = `AI 작업 #${d.sn} · ${TYPE[d.job_type] || d.job_type}`;
    head.querySelector('p').textContent = `${ST[d.status]?.label || d.status} · 시도 ${d.attempts}/${d.max_attempts} · 요청 ${kst(d.created_at)} ${d.requested_by || ''}${d.finished_at ? ` · 완료 ${kst(d.finished_at)}` : ''}${d.external_id ? ` · 외부 ID ${d.external_id}` : ''}`;
    const link = REF[d.ref_table] && d.ref_sn ? `<a class="btn btn-neutral" href="${REF[d.ref_table]}${d.ref_sn}">${d.ref_table} #${d.ref_sn} 열기</a>` : '';
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>요청 (비식별 처리 후)</h3>
        <pre class="intake-modal__message rule-pre" style="max-height:300px">${esc(JSON.stringify(d.request_payload, null, 2))}</pre>
        <h3>결과</h3>
        <pre class="intake-modal__message rule-pre" style="max-height:220px">${d.response_payload ? esc(JSON.stringify(d.response_payload, null, 2)) : '<span class="hint">아직 결과가 없습니다.</span>'}</pre>
        ${d.last_error ? `<p class="error-box" style="margin:8px 0 0">${esc(d.last_error)}</p>` : ''}
      </section>
      <section class="intake-modal__col">
        <h3>이벤트 로그 <small>${(d.logs || []).length}건</small></h3>
        ${(d.logs || []).length ? `<ol class="intake-timeline" style="max-height:520px">${d.logs.map((l) => `<li><time>${esc(kst(l.created_at))}</time><div><strong>${esc(l.event)}</strong>${l.detail ? `<p>${esc(l.detail)}</p>` : ''}</div></li>`).join('')}</ol>` : '<p class="hint">로그가 없습니다.</p>'}
      </section>`;
    actions.innerHTML = `${link}${(d.status === 'FAILED' || d.status === 'DEAD') && role !== 'TEACHER' ? '<button type="button" class="btn btn-primary" data-act="retry">재시도</button>' : ''}<button type="button" class="btn btn-neutral" data-close>닫기</button>`;
    actions.querySelector('a')?.addEventListener('click', close);
    actions.querySelector('[data-act="retry"]')?.addEventListener('click', async () => {
      if (!await confirmModal('재시도', '작업을 다시 대기열에 넣습니다. 워커가 곧 처리합니다.', { danger: false, submitLabel: '재시도' })) return;
      error.textContent = '';
      try { await api.post(`/api/ai/jobs/${sn}/retry`, {}); onChange(); await render(); } catch (e) { error.textContent = e.message; }
    });
  }
  try { await render(); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}
