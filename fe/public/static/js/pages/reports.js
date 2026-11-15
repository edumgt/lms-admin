// 학부모 리포트 · 알림톡 (6단계). Route: #/reports[?sn=]
// 기간 집계(코드) → AI 문구 초안 → 상담실장/대표 확정 → 알림톡(Mock) 링크 발송 → 열람 여부. 주 2회 자동 생성 일정 관리.
import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { AREA_LABEL, kst, myRole, shareLink } from './levelTests.js';

const ST = { DRAFT: { label: '초안', pill: 'pill-reserved' }, APPROVED: { label: '승인', pill: 'pill-contacted' }, SENT: { label: '발송', pill: 'pill-done' }, FAILED: { label: '실패', pill: 'pill-cancelled' } };
const JOB = { QUEUED: '대기', RUNNING: '생성중', SUCCEEDED: '완료', FAILED: '실패', DEAD: '중단' };
const dash = (v) => (v === null || v === undefined || v === '' ? '-' : String(v));
const pillOf = (map, s) => `<span class="pill ${map[s]?.pill || 'pill-cancelled'}">${esc(map[s]?.label || s || '-')}</span>`;
const today = () => new Date(Date.now() + 9 * 3600 * 1000).toISOString().slice(0, 10);
const daysAgo = (n) => new Date(Date.now() + 9 * 3600 * 1000 - n * 86400000).toISOString().slice(0, 10);

/** 이번 달부터 거슬러 n 개의 "YYYY-MM". */
function recentMonths(n) {
  const out = [];
  const d = new Date();
  for (let i = 0; i < n; i++) { out.push(`${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`); d.setDate(1); d.setMonth(d.getMonth() - 1); }
  return out;
}

export function renderReports(view, query = {}) {
  const state = { page: 1, status: '', q: '' };
  view.innerHTML = `
    <div class="page-head">
      <div><h1>학부모 리포트</h1><p>출결·성취도·숙제·오답·다음 과제 수치는 자동 집계되고 설명 문구만 AI 가 초안을 씁니다. 확정 후 알림톡 링크로 발송합니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card">
      <form class="toolbar intake-toolbar">
        <div class="chips" role="group" aria-label="상태 필터"></div>
        <input class="input grow" name="q" placeholder="학생 이름" aria-label="검색어">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
        <button class="btn btn-neutral" type="button" data-act="generate">리포트 생성</button>
        <button class="btn btn-neutral" type="button" data-act="schedules">자동 생성 일정</button>
      </form>
      <div id="grid"></div>
    </div>`;
  const kpis = view.querySelector('.intake-kpis');
  const chips = view.querySelector('.chips');
  const form = view.querySelector('form');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '생성', field: 'createdAt', minWidth: 140, valueFormatter: (p) => kst(p.value) },
      { headerName: '학생', field: 'studentName', minWidth: 100, cellClass: 'cell-link' },
      { headerName: 'PDF', minWidth: 92, maxWidth: 104, sortable: false, suppressExcelExport: true, cellRenderer: (p) => {
        const b = document.createElement('button'); b.type = 'button'; b.className = 'btn btn-neutral'; b.textContent = 'PDF 보기'; b.style.cssText = 'min-height:28px;padding:3px 8px;font-size:11px;white-space:nowrap';
        b.addEventListener('click', async (e) => { e.stopPropagation(); try { await api.openBlob(`/api/reports/${p.data.sn}/pdf`); } catch (err) { await confirmModal('PDF 열기 실패', err.message, { submitLabel: '확인' }); } });
        return b;
      } },
      { headerName: '반', field: 'className', minWidth: 140, valueFormatter: (p) => dash(p.value) },
      { headerName: '기간', field: 'periodFrom', minWidth: 190, valueFormatter: (p) => `${p.value} ~ ${p.data.periodTo}` },
      { headerName: '상태', field: 'status', minWidth: 90, cellRenderer: (p) => pillOf(ST, p.value) },
      { headerName: 'AI 초안', field: 'aiJobStatus', minWidth: 90, valueFormatter: (p) => (p.data.draftText ? '있음' : JOB[p.value] || dash(p.value)) },
      { headerName: '승인', field: 'approvedAt', minWidth: 160, valueFormatter: (p) => (p.value ? `${kst(p.value)} · ${p.data.approvedBy}` : '-') },
      { headerName: '발송', field: 'sentCount', minWidth: 70, valueFormatter: (p) => (p.value ? `${p.value}회` : '-') },
      { headerName: '열람', field: 'viewedAt', minWidth: 140, valueFormatter: (p) => kst(p.value) },
      { headerName: '보호자', field: 'guardianPhone', minWidth: 130, valueFormatter: (p) => `${dash(p.value)}${p.data.alimtalkOptin === 'N' ? ' (수신거부)' : ''}` },
    ],
    onRowClicked: (row) => openReportModal(row.sn, refresh),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => { state.page = Math.floor(((state.page - 1) * state.size) / size) + 1; state.size = size; load(); },
  });
  state.size = grid.pageSize;
  function renderChips(by = {}) {
    const total = Object.values(by).reduce((a, b) => a + Number(b || 0), 0);
    chips.innerHTML = [['', '전체', total], ...Object.entries(ST).map(([k, v]) => [k, v.label, by[k] ?? 0])].map(([value, label, count]) => `<button type="button" class="chip ${state.status === value ? 'active' : ''}" data-status="${value}">${esc(label)} <b>${fmt.number(count)}</b></button>`).join('');
  }
  renderChips();
  chips.addEventListener('click', (e) => { const b = e.target.closest('[data-status]'); if (!b) return; state.status = b.dataset.status; state.page = 1; chips.querySelectorAll('.chip').forEach((c) => c.classList.toggle('active', c === b)); load(); });
  form.addEventListener('submit', (e) => { e.preventDefault(); Object.assign(state, { page: 1, q: form.q.value.trim() }); load(); });
  form.addEventListener('reset', () => setTimeout(() => { state.status = ''; form.requestSubmit(); }, 0));
  form.querySelector('[data-act="generate"]').addEventListener('click', async () => {
    let students = []; let classes = [];
    try { [students, classes] = await Promise.all([api.get('/api/lms-students', { page: 1, size: 100, status: 'ENROLLED' }).then((d) => d.items), api.get('/api/classes', { active: true })]); } catch { /* ignore */ }
    const v = await openFormModal({
      title: '리포트 생성', message: '학생 한 명 또는 반 전체의 기간 리포트를 만듭니다. 수치는 즉시 집계되고 AI 문구 초안은 잠시 후 채워집니다. "월간 요약"을 고르면 그 달 1일~말일 기준으로 만들어지고 PDF 에 주차별 흐름이 들어갑니다.',
      fields: [
        { name: 'studentSn', label: '학생', type: 'select', options: [['', '선택 안 함'], ...students.map((s) => [String(s.sn), `${s.name} (${s.className || '반 없음'})`])] },
        { name: 'classSn', label: '또는 반 전체', type: 'select', options: [['', '선택 안 함'], ...classes.map((c) => [String(c.sn), `${c.name} · ${c.members}명`])] },
        { name: 'month', label: '월간 요약', type: 'select', options: [['', '사용 안 함 (아래 기간으로)'], ...recentMonths(4).map((m) => [m, `${m} 한 달`])] },
        { name: 'from', label: '시작일', type: 'date', value: daysAgo(6), required: true }, { name: 'to', label: '종료일', type: 'date', value: today(), required: true },
      ], submitLabel: '생성',
    });
    if (!v) return;
    try {
      const r = await api.post('/api/reports/generate', { studentSn: v.studentSn ? Number(v.studentSn) : null, classSn: !v.studentSn && v.classSn ? Number(v.classSn) : null, from: v.from, to: v.to, month: v.month || null });
      refresh();
      if (r.sn) openReportModal(r.sn, refresh); else await confirmModal('생성 완료', `${(r.generated || []).length}명의 리포트를 만들었습니다.`, { danger: false, submitLabel: '확인' });
    } catch (err) { await confirmModal('실패', err.message, { submitLabel: '확인' }); }
  });
  form.querySelector('[data-act="schedules"]').addEventListener('click', () => openSchedulesModal());
  async function loadStats() {
    try {
      const s = await api.get('/api/reports/stats');
      renderChips(s.byStatus);
      kpis.innerHTML = `<span class="intake-kpi ${s.byStatus.DRAFT ? 'is-warn' : ''}"><small>확정 대기</small><b>${fmt.number(s.byStatus.DRAFT)}</b></span><span class="intake-kpi ${s.byStatus.APPROVED ? 'is-warn' : ''}"><small>발송 대기</small><b>${fmt.number(s.byStatus.APPROVED)}</b></span><span class="intake-kpi"><small>열람</small><b>${fmt.number(s.viewed)} / ${fmt.number(s.byStatus.SENT)}</b></span><span class="intake-kpi"><small>자동 일정</small><b>${fmt.number(s.schedules)}</b></span><span class="intake-kpi"><small>발송 채널</small><b style="font-size:13px">${esc(s.provider)}</b></span>`;
    } catch (err) { kpis.innerHTML = `<span class="intake-kpi is-warn"><small>${esc(err.message)}</small></span>`; }
  }
  async function load() { grid.loading(); try { const d = await api.get('/api/reports', state); grid.setData(d.items, d); } catch (err) { grid.showMessage(err.message); } }
  function refresh() { load(); loadStats(); }
  refresh();
  if (query.sn) openReportModal(Number(query.sn), refresh);
  return () => grid.destroy();
}

export function metricsHtml(m) {
  if (!m) return '<p class="hint">집계 없음</p>';
  const att = m.attendance || {}; const ach = m.achievement || {}; const hw = m.homework || {}; const next = m.nextTasks || {}; const purchases = m.purchases || {}; const profile = m.student || {};
  const areas = Object.entries(ach.byArea || {});
  return `
    <dl class="record-modal__fields intake-modal__fields">
      <dt>출결</dt><dd>${att.sessions ? `출석 ${att.PRESENT} · 지각 ${att.LATE} · 결석 ${att.ABSENT} · 공결 ${att.EXCUSED} (출석률 ${att.rate}%)` : '수업 없음'}</dd>
      <dt>성취도</dt><dd>${ach.overallPct !== null && ach.overallPct !== undefined ? `데일리 테스트 ${(ach.tests || []).length}회 · 평균 ${ach.overallPct}%` : '데일리 테스트 없음'}</dd>
      <dt>숙제</dt><dd>${hw.assigned ? `배포 ${hw.assigned} · 제출 ${hw.submitted} (${hw.submitRate}%)${hw.overdue ? ` · 마감 지남 ${hw.overdue}` : ''}${hw.scorePct !== null && hw.scorePct !== undefined ? ` · 정답률 ${hw.scorePct}%` : ''}` : '숙제 없음'}</dd>
      <dt>오답</dt><dd>${(m.mistakes || []).length ? m.mistakes.map((x) => `${x.label} ${x.wrong}/${x.graded}`).join(' · ') : '-'}</dd>
      <dt>수강 정보</dt><dd>${[profile.className, profile.teacherName && `담당 ${profile.teacherName}`, profile.weekdays && `${profile.weekdays} ${profile.startTime || ''}~${profile.endTime || ''}`].filter(Boolean).map(esc).join(' · ') || '-'}</dd>
      <dt>구매 이력</dt><dd>${purchases.count ? `전체 ${purchases.count}건 · 합계 ${fmt.number(purchases.totalAmount || 0)}원` : '구매 이력 없음'} <small>PDF에는 항목별 이력이 포함됩니다.</small></dd>
      <dt>다음 과제</dt><dd style="white-space:normal">${[...(next.pendingHomework || []).map((h) => `숙제 「${esc(h.title)}」${h.dueAt ? ` (마감 ${kst(h.dueAt)})` : ''}`), ...(next.upcomingSessions || []).map((s) => `${esc(s.sessionDate)} 수업${s.topic ? ` · ${esc(s.topic)}` : ''}`)].join('<br>') || '-'}</dd>
    </dl>
    ${areas.length ? `<table class="score-table" style="margin-top:8px"><thead><tr><th>영역</th><th>회</th><th>점수</th><th>정답률</th></tr></thead><tbody>${areas.map(([k, a]) => `<tr><td>${esc(a.label || AREA_LABEL[k] || k)}</td><td>${a.count}</td><td class="num">${a.score} / ${a.max}</td><td><div class="bar"><i style="width:${Math.min(100, Number(a.pct) || 0)}%"></i><span>${a.pct}%</span></div></td></tr>`).join('')}</tbody></table>` : ''}
    ${(purchases.items || []).length ? `<details style="margin-top:10px"><summary>구매·수강 이력 ${purchases.items.length}건</summary><table class="score-table" style="margin-top:8px"><thead><tr><th>구분</th><th>구매일</th><th>상품 / 강좌</th><th>금액</th><th>상태</th></tr></thead><tbody>${purchases.items.map((p) => `<tr><td>${esc(p.type)}</td><td>${esc(dash(p.date))}</td><td>${esc(dash(p.name))}</td><td class="num">${fmt.number(p.price || 0)}원</td><td>${esc(dash(p.status))}</td></tr>`).join('')}</tbody></table></details>` : ''}`;
}

export async function openReportModal(sn, onChange = () => {}) {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="리포트">
      <header class="record-modal__head"><div><h2>리포트 #${esc(sn)}</h2><p>불러오는 중…</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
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
  const role = await myRole();
  const canEdit = role === 'OWNER' || role === 'COUNSELOR';
  async function run(fn) { error.textContent = ''; try { render(await fn()); onChange(); } catch (err) { error.textContent = err.message; } }
  function render(r) {
    head.querySelector('h2').textContent = `리포트 #${r.sn} · ${r.studentName}`;
    head.querySelector('p').textContent = `${r.periodFrom} ~ ${r.periodTo} · ${r.className || '반 없음'} · ${ST[r.status]?.label || r.status} · 생성 ${kst(r.createdAt)}${r.approvedAt ? ` · 승인 ${kst(r.approvedAt)} ${r.approvedBy}` : ''}${r.viewedAt ? ` · 열람 ${kst(r.viewedAt)}` : ''}`;
    const sent = r.status === 'SENT';
    body.innerHTML = `
      <section class="intake-modal__col">
        <h3>집계 수치 <small>코드 산출</small></h3>
        ${metricsHtml(r.metrics)}
        <h3>열람 링크 <small>만료 ${kst(r.viewExpires)}</small></h3>
        <div class="intake-modal__row" style="margin:0"><input class="input" value="${esc(r.viewUrl)}" readonly style="flex:1;min-width:0"><button type="button" class="btn btn-neutral" data-act="copy">복사</button><button type="button" class="btn btn-neutral" data-act="pdf" title="방사형 차트 중심 A4 요약 (알림톡 첨부와 같은 문서)">${r.monthly ? '월간 PDF' : 'PDF'}</button></div>
      </section>
      <section class="intake-modal__col">
        <h3>본문 <small>AI 초안 ${r.draftText ? '있음' : JOB[r.aiJobStatus] || '-'}</small></h3>
        ${r.draftText && r.finalText !== r.draftText ? `<p class="hint" style="margin:0 0 4px">AI 초안</p><p class="intake-modal__message" style="max-height:140px;overflow:auto">${esc(r.draftText)}</p>` : ''}
        <form class="intake-modal__action" data-form="text">
          <textarea class="input" name="finalText" rows="9" maxlength="6000" ${sent || !canEdit ? 'readonly' : ''} placeholder="${r.draftText ? '비워 두면 AI 초안을 그대로 확정합니다.' : 'AI 초안이 준비되면 여기에 표시됩니다. 직접 작성해도 됩니다.'}">${esc(r.finalText || r.draftText || '')}</textarea>
          ${sent || !canEdit ? '' : `<div class="intake-modal__row">
            <button type="button" class="btn btn-neutral" data-act="regen">AI 다시 생성</button>
            <span class="grow"></span>
            ${r.status === 'DRAFT' || r.status === 'FAILED' ? '<button type="button" class="btn btn-neutral" data-act="save">본문 저장</button><button type="submit" class="btn btn-primary">승인</button>' : ''}
            ${r.status === 'APPROVED' || r.status === 'FAILED' ? `<button type="button" class="btn btn-primary" data-act="send" ${r.alimtalkOptin === 'N' ? 'disabled title="보호자 수신 거부"' : ''}>알림톡 발송</button>` : ''}
          </div>`}
        </form>
        <h3>발송 이력 <small>${(r.notifications || []).length}건 · 보호자 ${esc(dash(r.guardianName))} ${esc(dash(r.guardianPhone))}${r.alimtalkOptin === 'N' ? ' · 수신 거부' : ''}</small></h3>
        ${(r.notifications || []).length ? `<ol class="intake-timeline" style="max-height:160px">${r.notifications.map((n) => `<li><time>${esc(kst(n.createdAt))}</time><div><strong>${esc(n.status)} · ${esc(n.provider || '')}${n.providerMsgId ? ` · ${esc(n.providerMsgId)}` : ''}</strong>${n.error ? `<p>${esc(n.error)}</p>` : ''}<small>${esc(n.recipientPhone)} · ${esc(n.templateCode || '')}</small></div></li>`).join('')}</ol>` : '<p class="hint">아직 발송하지 않았습니다.</p>'}
      </section>`;
    body.querySelector('[data-act="copy"]').addEventListener('click', () => shareLink(r.viewUrl, '리포트 열람 링크'));
    body.querySelector('[data-act="pdf"]').addEventListener('click', async () => { error.textContent = ''; try { await api.openBlob(`/api/reports/${sn}/pdf`); } catch (err) { error.textContent = err.message; } });
    const f = body.querySelector('[data-form="text"]');
    f.addEventListener('submit', async (e) => { e.preventDefault(); if (!await confirmModal('리포트 승인', '본문을 확정합니다. 승인 후 알림톡을 발송할 수 있습니다.', { danger: false, submitLabel: '승인' })) return; run(() => api.post(`/api/reports/${sn}/approve`, { finalText: f.finalText.value.trim() })); });
    body.querySelector('[data-act="save"]')?.addEventListener('click', () => run(() => api.put(`/api/reports/${sn}/text`, { finalText: f.finalText.value.trim() })));
    body.querySelector('[data-act="regen"]')?.addEventListener('click', () => run(() => api.post(`/api/reports/${sn}/regenerate`, {})));
    body.querySelector('[data-act="send"]')?.addEventListener('click', async () => { if (!await confirmModal('알림톡 발송', `${r.guardianName || '보호자'} (${r.guardianPhone}) 에게 열람 링크를 보냅니다. 현재 채널: ${r.notifications?.[0]?.provider || 'MOCK'}.`, { danger: false, submitLabel: '발송' })) return; run(() => api.post(`/api/reports/${sn}/send`, {})); });
  }
  try { render(await api.get(`/api/reports/${sn}`)); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}

export async function openSchedulesModal() {
  const wrap = document.createElement('div');
  wrap.className = 'record-modal intake-modal';
  wrap.innerHTML = `
    <div class="record-modal__backdrop" data-close></div>
    <section class="record-modal__panel" role="dialog" aria-modal="true" aria-label="자동 생성 일정">
      <header class="record-modal__head"><div><h2>리포트 자동 생성 일정</h2><p>요일·시각이 되면 최근 7일 리포트 초안을 자동으로 만듭니다 (기본 수·토 18:00). 승인·발송은 사람이 합니다.</p></div><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="record-modal__body"></div>
      <footer class="record-modal__actions"><p class="form-error" role="alert"></p><button type="button" class="btn btn-primary" data-act="add">학생 추가</button><button type="button" class="btn btn-neutral" data-close>닫기</button></footer>
    </section>`;
  document.body.append(wrap);
  const close = () => { document.removeEventListener('keydown', onKey); wrap.remove(); };
  const onKey = (e) => { if (e.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  wrap.addEventListener('click', (e) => { if (e.target.closest('[data-close]')) close(); });
  const body = wrap.querySelector('.record-modal__body');
  const error = wrap.querySelector('.form-error');
  async function render() {
    const rows = await api.get('/api/reports/schedules');
    body.innerHTML = `<div class="intake-timeline" style="max-height:60vh"><table class="score-table"><thead><tr><th>학생</th><th>반</th><th>요일</th><th>시각</th><th>다음 실행</th><th>상태</th><th></th></tr></thead><tbody>
      ${rows.map((s) => `<tr><td>${esc(s.studentName)}</td><td>${esc(dash(s.className))}</td><td>${esc(s.weekdays)}</td><td>${esc(String(s.runTime).slice(0, 5))}</td><td>${esc(kst(s.nextRunAt))}</td><td>${s.active === 'Y' ? '<span class="pill pill-done">켜짐</span>' : '<span class="pill pill-cancelled">꺼짐</span>'}</td><td><button type="button" class="btn btn-neutral" data-toggle="${s.studentSn}" data-wd="${esc(s.weekdays)}" data-rt="${esc(String(s.runTime).slice(0, 5))}" data-next="${s.active === 'Y' ? 'false' : 'true'}">${s.active === 'Y' ? '끄기' : '켜기'}</button></td></tr>`).join('') || '<tr><td colspan="7" class="hint">등록된 일정이 없습니다.</td></tr>'}
    </tbody></table></div>`;
    body.querySelectorAll('[data-toggle]').forEach((b) => b.addEventListener('click', async () => { error.textContent = ''; try { await api.put(`/api/reports/schedules/${b.dataset.toggle}`, { weekdays: b.dataset.wd, runTime: b.dataset.rt, active: b.dataset.next === 'true' }); await render(); } catch (err) { error.textContent = err.message; } }));
  }
  wrap.querySelector('[data-act="add"]').addEventListener('click', async () => {
    let students = [];
    try { students = (await api.get('/api/lms-students', { page: 1, size: 100, status: 'ENROLLED' })).items; } catch { /* ignore */ }
    const v = await openFormModal({ title: '자동 생성 일정 추가', fields: [{ name: 'studentSn', label: '학생', type: 'select', required: true, options: students.map((s) => [String(s.sn), `${s.name} (${s.className || '반 없음'})`]) }, { name: 'weekdays', label: '요일', value: 'WED,SAT' }, { name: 'runTime', label: '시각', type: 'time', value: '18:00' }] });
    if (!v) return;
    error.textContent = '';
    try { await api.put(`/api/reports/schedules/${v.studentSn}`, { weekdays: v.weekdays, runTime: v.runTime, active: true }); await render(); } catch (err) { error.textContent = err.message; }
  });
  try { await render(); } catch (err) { body.innerHTML = `<p class="error-box">${esc(err.message)}</p>`; }
}
