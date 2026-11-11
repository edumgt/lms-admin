// 룰·프롬프트·템플릿 관리 (7단계). Route: #/rules
// lms_rule_asset: 코드별 버전 목록, 내용 보기, 새 버전 등록(JSON 룰은 파싱 검사), 활성화. 발주처 규칙·프롬프트가 들어오면 여기서 교체한다.
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { kst, myRole } from './levelTests.js';

export const KINDS = { SCORING_RULE: '채점 규칙', PLACEMENT_RULE: '배정 규칙', PROMPT: '프롬프트', REPORT_TEMPLATE: '리포트 양식', HOMEWORK_RULE: '숙제 규칙', PAGE_TEMPLATE: '페이지 템플릿' };
const JSON_KINDS = ['SCORING_RULE', 'PLACEMENT_RULE', 'HOMEWORK_RULE', 'PAGE_TEMPLATE'];
const USED_BY = { LEVEL_TEST_SCORING: '레벨테스트 자동채점', CLASS_PLACEMENT: '진단서 권장 반', DIAGNOSIS_PROMPT: 'AI 진단 문구', FEEDBACK_PROMPT: 'AI 오답 피드백', HOMEWORK_PROMPT: 'AI 보충 숙제', REPORT_PROMPT: 'AI 리포트 문구', PARENT_REPORT: '학부모 리포트 양식', CURRICULUM_PAGE: '학생 사이트 커리큘럼 페이지' };
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));

function validate(kind, content) {
  if (!JSON_KINDS.includes(kind)) return null;
  try { JSON.parse(content); return null; } catch (e) { return `JSON 형식 오류: ${e.message}`; }
}
function pretty(kind, content) {
  if (!JSON_KINDS.includes(kind)) return content || '';
  try { return JSON.stringify(JSON.parse(content), null, 2); } catch { return content || ''; }
}

export function renderRules(view) {
  const state = { kind: '', code: '' };
  view.innerHTML = `
    <div class="page-head">
      <div><h1>룰 · 프롬프트 · 템플릿</h1><p>채점·배정 규칙(JSON), AI 프롬프트, 리포트·페이지 양식을 버전으로 관리합니다. 코드별로 활성 버전 하나가 실제 처리에 쓰입니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="종류"></div>
        <input class="input" name="code" placeholder="코드 (예: LEVEL_TEST_SCORING)" aria-label="코드" style="width:260px">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
        <span class="grow"></span>
        <button class="btn btn-neutral" type="button" data-act="new">새 자산 등록</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => 0),
      { headerName: '종류', field: 'kind', minWidth: 120, valueFormatter: (p) => KINDS[p.value] || p.value },
      { headerName: '코드', field: 'code', minWidth: 190, cellClass: 'cell-link' },
      { headerName: '버전', field: 'version', minWidth: 70 },
      { headerName: '제목', field: 'title', minWidth: 240 },
      { headerName: '활성', field: 'active', minWidth: 80, cellRenderer: (p) => (p.value === 'Y' ? '<span class="pill pill-done">활성</span>' : '<span class="pill pill-cancelled">-</span>') },
      { headerName: '쓰임', field: 'code', minWidth: 190, valueFormatter: (p) => USED_BY[p.value] || '-' },
      { headerName: '크기', field: 'content_length', minWidth: 90, valueFormatter: (p) => `${fmt.number(p.value)}자` },
      { headerName: '등록', field: 'created_at', minWidth: 170, valueFormatter: (p) => `${kst(p.value)} · ${p.data.created_by || ''}` },
    ],
    onRowClicked: (row) => openRuleModal(row.sn, load),
    clientPaging: true,
  });
  const renderChips = () => { chips.innerHTML = [['', '전체'], ...Object.entries(KINDS).map(([k, v]) => [k, v])].map(([v, l]) => `<button type="button" class="chip ${state.kind === v ? 'active' : ''}" data-kind="${v}">${l}</button>`).join(''); };
  renderChips();
  chips.addEventListener('click', (e) => { const b = e.target.closest('[data-kind]'); if (!b) return; state.kind = b.dataset.kind; renderChips(); load(); });
  form.addEventListener('submit', (e) => { e.preventDefault(); state.code = form.code.value.trim(); load(); });
  form.addEventListener('reset', () => setTimeout(() => { state.kind = ''; renderChips(); form.requestSubmit(); }, 0));
  form.querySelector('[data-act="new"]').addEventListener('click', () => newVersion({}, load));
  async function load() {
    grid.loading();
    try {
      const rows = await api.get('/api/rules', state);
      grid.setData(rows, { page: 1, totalPages: 1, totalItems: rows.length });
      const codes = new Set(rows.map((r) => r.code)); const active = rows.filter((r) => r.active === 'Y').length;
      kpis.innerHTML = `<span class="intake-kpi"><small>코드</small><b>${codes.size}</b></span><span class="intake-kpi"><small>버전</small><b>${rows.length}</b></span><span class="intake-kpi ${active < codes.size ? 'is-warn' : ''}"><small>활성</small><b>${active} / ${codes.size}</b></span>`;
    } catch (err) { grid.showMessage(err.message); }
  }
  load();
  return () => grid.destroy();
}

async function newVersion(base, onDone) {
  const role = await myRole();
  if (role === 'TEACHER') { await confirmModal('권한 없음', '룰·프롬프트 등록은 상담실장·대표 권한입니다.', { submitLabel: '확인' }); return; }
  const v = await openFormModal({
    title: base.code ? `${base.code} 새 버전` : '새 자산 등록',
    message: 'JSON 종류(채점·배정·숙제 규칙, 페이지 템플릿)는 JSON 형식을 검사합니다. 등록 즉시 활성화하면 이전 버전은 비활성화됩니다.',
    fields: [
      { name: 'kind', label: '종류', type: 'select', required: true, value: base.kind || 'PROMPT', options: Object.entries(KINDS) },
      { name: 'code', label: '코드', required: true, value: base.code || '', placeholder: '대문자·밑줄, 예: DIAGNOSIS_PROMPT' },
      { name: 'title', label: '제목', required: true, value: base.title ? `${base.title} (개정)` : '' },
      { name: 'content', label: '내용', type: 'textarea', rows: 14, required: true, value: base.content ? pretty(base.kind, base.content) : '' },
      { name: 'activate', label: '등록 후 활성화', type: 'select', value: 'true', options: [['true', '예'], ['false', '아니오 (검토 후 활성화)']] },
    ], submitLabel: '등록',
  });
  if (!v) return;
  const err = validate(v.kind, v.content);
  if (err) { await confirmModal('등록 실패', err, { submitLabel: '확인' }); return newVersion({ ...v, title: v.title.replace(/ \(개정\)$/, '') }, onDone); }
  try { const r = await api.post('/api/rules', { kind: v.kind, code: v.code.trim().toUpperCase(), title: v.title.trim(), content: v.content, activate: v.activate === 'true' }); onDone(); openRuleModal(r.sn, onDone); }
  catch (e) { await confirmModal('등록 실패', e.message, { submitLabel: '확인' }); }
}

export async function openRuleModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="자산 상세">
      <header class="record-modal__head"><div><h2>자산 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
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
    const d = await api.get(`/api/rules/${sn}`);
    const versions = await api.get('/api/rules', { code: d.code });
    head.querySelector('h2').textContent = `${d.code} v${d.version} · ${d.title}`;
    head.querySelector('p').textContent = `${KINDS[d.kind] || d.kind} · ${d.active === 'Y' ? '활성' : '비활성'} · ${USED_BY[d.code] || ''} · ${kst(d.created_at)} ${d.created_by || ''}`;
    body.innerHTML = `
      <section class="intake-modal__col" style="grid-column:1 / -1">
        <h3>내용 <small>${JSON_KINDS.includes(d.kind) ? 'JSON' : '텍스트'} · ${fmt.number(String(d.content || '').length)}자</small></h3>
        <pre class="intake-modal__message rule-pre">${esc(pretty(d.kind, d.content))}</pre>
        <h3>버전 이력 <small>${versions.length}건</small></h3>
        <div class="intake-timeline" style="max-height:180px"><table class="score-table"><thead><tr><th>버전</th><th>제목</th><th>활성</th><th>등록</th><th></th></tr></thead><tbody>
          ${versions.map((v) => `<tr class="${v.sn === d.sn ? 'is-ok' : ''}"><td>v${v.version}</td><td>${esc(v.title)}</td><td>${v.active === 'Y' ? '활성' : '-'}</td><td>${esc(kst(v.created_at))} · ${esc(v.created_by || '')}</td><td>${v.sn === d.sn ? '보는 중' : `<button type="button" class="btn btn-neutral" data-open="${v.sn}">보기</button>`}</td></tr>`).join('')}
        </tbody></table></div>
      </section>`;
    body.querySelectorAll('[data-open]').forEach((b) => b.addEventListener('click', () => { close(); openRuleModal(Number(b.dataset.open), onChange); }));
    actions.innerHTML = role === 'TEACHER' ? '<button type="button" class="btn btn-neutral" data-close>닫기</button>' : `
      <button type="button" class="btn btn-neutral" data-act="new">이 내용으로 새 버전</button>
      ${d.active === 'Y' ? '' : '<button type="button" class="btn btn-primary" data-act="activate">이 버전 활성화</button>'}
      <button type="button" class="btn btn-neutral" data-close>닫기</button>`;
    actions.querySelector('[data-act="new"]')?.addEventListener('click', () => { close(); newVersion(d, onChange); });
    actions.querySelector('[data-act="activate"]')?.addEventListener('click', async () => {
      if (!await confirmModal('버전 활성화', `${d.code} v${d.version} 을 활성화하고 다른 버전은 비활성화합니다. 이후 채점·AI 요청부터 적용됩니다.`, { danger: false, submitLabel: '활성화' })) return;
      error.textContent = '';
      try { await api.post(`/api/rules/${sn}/activate`, {}); onChange(); await render(); } catch (e) { error.textContent = e.message; }
    });
  }
  try { await render(); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}
