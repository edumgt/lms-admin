import { api } from '../api.js';
import { monthlyLine, rankedBars } from '../charts.js';
import { esc, fmt } from '../dom.js';

const TILES = [
  { key: 'members', label: '수강회원 (온라인)', unit: '명', detail: () => '탈퇴 회원 제외' },
  { key: 'consultingMembers', label: '상담회원 (온·오프라인)', unit: '명', detail: (s) => `온라인 ${fmt.number(s.members)}명 · 오프라인 ${fmt.number(s.offlineMembers)}명` },
  { key: 'offlineClasses', label: '오프라인 반', unit: '개', detail: (s) => `운영 중 · 전체 ${fmt.number(s.offlineClassesTotal)}개` },
  { key: 'orders', label: '결제/신청', unit: '건' },
  { key: 'courses', label: '개설강좌', unit: '개' },
  { key: 'bookSales', label: '교재매출', unit: '원' },
  { key: 'courseSales', label: '강좌매출', unit: '원' },
  { key: 'monthSales', label: '최근 3개월 강좌매출', unit: '원' },
];
const DASHBOARD_RANK_LIMIT = 8;

function rankedItems(items, labelKey) {
  return [...(items || [])]
    .map((row) => ({ label: row[labelKey] || '(미지정)', value: Number(row.count) || 0 }))
    .sort((a, b) => b.value - a.value || a.label.localeCompare(b.label, 'ko'));
}

function openRankingModal(view, { title, subtitle, items, unit }) {
  const rows = rankedItems(items, title === '강좌별 수강인원' ? 'course' : 'exam');
  const modal = document.createElement('div');
  modal.className = 'ranking-modal';
  modal.setAttribute('role', 'dialog');
  modal.setAttribute('aria-modal', 'true');
  modal.setAttribute('aria-labelledby', 'ranking-modal-title');
  modal.innerHTML = `
    <div class="ranking-modal__backdrop" data-close-modal></div>
    <section class="ranking-modal__panel" tabindex="-1">
      <header class="ranking-modal__head">
        <div><h2 id="ranking-modal-title">${esc(title)} 전체</h2><p>${esc(subtitle)} · 총 ${fmt.number(rows.length)}개</p></div>
        <button type="button" class="ranking-modal__close" aria-label="닫기" data-close-modal>×</button>
      </header>
      <div class="ranking-modal__body">
        <table class="ranking-table"><thead><tr><th scope="col">순위</th><th scope="col">항목</th><th scope="col">${esc(subtitle)}</th></tr></thead>
        <tbody>${rows.length ? rows.map((item, index) => `<tr><td>${index + 1}</td><td>${esc(item.label)}</td><td>${esc(fmt.number(item.value))}${esc(unit)}</td></tr>`).join('') : '<tr><td colspan="3" class="ranking-table__empty">집계 데이터가 없습니다.</td></tr>'}</tbody></table>
      </div>
    </section>`;
  document.body.append(modal);
  const panel = modal.querySelector('.ranking-modal__panel');
  const close = () => { document.removeEventListener('keydown', onKeydown); modal.remove(); };
  const onKeydown = (event) => { if (event.key === 'Escape') close(); };
  modal.addEventListener('click', (event) => { if (event.target.closest('[data-close-modal]')) close(); });
  document.addEventListener('keydown', onKeydown);
  panel.focus();
}

export async function renderDashboard(view) {
  view.innerHTML = `
    <div class="page-head"><div><h1>대시보드</h1><p>운영 현황 요약</p></div><div class="intake-kpis" id="lms-kpis" aria-live="polite"></div></div>
    <div class="stats stats--dashboard">${TILES.map((t) => `
      <div class="stat" data-key="${t.key}"><div class="k">${t.label}</div><div class="v">–</div>${t.detail ? '<div class="meta"></div>' : ''}</div>`).join('')}
    </div>
    <div class="dash-charts">
      <div class="card"><h2>월별 매출 추이</h2><p class="sub">세금계산서 기준 월 합계</p><div id="c-trend" class="chart-surface loading">불러오는 중…</div></div>
      <div class="grid-2">
        <div class="card"><div class="card__title-row"><div><h2>강좌별 수강인원</h2><p class="sub">수강 신청 건수 · 상위 8개</p></div><button type="button" class="card__more" data-ranking="course">more <span aria-hidden="true">→</span></button></div><div id="c-course" class="chart-surface loading">불러오는 중…</div></div>
        <div class="card"><div class="card__title-row"><div><h2>시험별 응시인원</h2><p class="sub">응시자 수 · 상위 8개</p></div><button type="button" class="card__more" data-ranking="exam">more <span aria-hidden="true">→</span></button></div><div id="c-exam" class="chart-surface loading">불러오는 중…</div></div>
      </div>
    </div>`;

  // Fit the three charts into the space below the tiles so the dashboard never needs a page scrollbar.
  const charts = view.querySelector('.dash-charts');
  const CARD_CHROME = 40 + 46; // card padding + title/subtitle block
  function chartHeights() {
    const content = charts.closest('.content');
    const top = charts.getBoundingClientRect().top + window.scrollY;
    const avail = window.innerHeight - top - (parseFloat(getComputedStyle(content).paddingBottom) || 0) - 20; // row gap
    const stacked = window.matchMedia('(max-width: 900px)').matches;
    if (stacked) { charts.classList.remove('compact'); return { trend: 260, ranked: 260 }; }
    // Short viewports: all three charts in one row instead of two rows.
    const compact = avail < 560;
    charts.classList.toggle('compact', compact);
    if (compact) {
      const h = Math.max(150, avail + 20 - CARD_CHROME);
      return { trend: h, ranked: h };
    }
    return { trend: Math.max(170, Math.floor(avail * 0.45) - CARD_CHROME), ranked: Math.max(170, Math.floor(avail * 0.55) - CARD_CHROME) };
  }
  const heights = chartHeights();

  const [dash, sales, courses, exams] = await Promise.allSettled([
    api.get('/api/dashboard'),
    api.get('/api/stats/monthly-sales'),
    api.get('/api/stats/course-enrollment'),
    api.get('/api/stats/exam-takers'),
  ]);
  if (view.querySelector('.dash-charts') !== charts) return () => {};

  if (dash.status === 'fulfilled') {
    TILES.forEach((t) => {
      const v = dash.value.summary[t.key];
      view.querySelector(`[data-key="${t.key}"] .v`).innerHTML = `${esc(fmt.number(v))}<small>${t.unit}</small>`;
      if (t.detail) view.querySelector(`[data-key="${t.key}"] .meta`).textContent = t.detail(dash.value.summary);
    });
  }

  // LMS 오늘 할 일 (접수·채점·진단·출결). 역할에 따라 항목이 다르다. 실패해도 대시보드 나머지는 그대로 보인다.
  api.get('/api/dashboard/lms').then((k) => {
    const items = k.role === 'TEACHER'
      ? [['담당 반', k.myClasses, '#/classes'], ['담당 학생', k.myStudents, '#/lms-students'], ['오늘 수업', k.sessionsToday, '#/attendance'], ['출결 미입력', k.attendancePending, '#/attendance', true]]
      : [['오늘 접수', k.intakesToday, '#/intakes'], ['미처리 접수', k.intakesOpen, '#/intakes', true], ['채점 대기', k.attemptsToScore, '#/level-tests', true], ['진단 확정 대기', k.diagnosesDraft, '#/diagnoses', true], ['재원생', k.enrolled, '#/lms-students'], ['오늘 출결 미입력', k.attendancePending, '#/attendance', true], ['숙제 검토', k.homeworkToReview, '#/homework-review', true], ['리포트 확정', k.reportsToApprove, '#/reports', true], ['AI 실패', k.aiFailed, '#/ai-jobs', true]];
    view.querySelector('#lms-kpis').innerHTML = items.map(([label, v, href, warn]) => `<a class="intake-kpi ${warn && Number(v) > 0 ? 'is-warn' : ''}" href="${href}" style="text-decoration:none;color:inherit"><small>${esc(label)}</small><b>${esc(fmt.number(v))}</b></a>`).join('');
  }).catch(() => { /* LMS 역할이 없으면 비워 둔다 */ });

  const drawn = [];
  show(view.querySelector('#c-trend'), sales, (box, d) =>
    drawn.push([monthlyLine(box, [{ name: '매출', data: d.taxSales.map((r) => ({ x: r.month, y: r.amount })) }], { height: heights.trend }), 'trend']));
  show(view.querySelector('#c-course'), courses, (box, d) =>
    drawn.push([rankedBars(box, rankedItems(d.items, 'course').slice(0, DASHBOARD_RANK_LIMIT), { unit: '명', height: heights.ranked }), 'ranked']));
  show(view.querySelector('#c-exam'), exams, (box, d) =>
    drawn.push([rankedBars(box, rankedItems(d.items, 'exam').slice(0, DASHBOARD_RANK_LIMIT), { unit: '명', height: heights.ranked }), 'ranked']));

  const rankingData = {
    course: courses.status === 'fulfilled' ? courses.value.items : [],
    exam: exams.status === 'fulfilled' ? exams.value.items : [],
  };
  const onMore = (event) => {
    const kind = event.target.closest('[data-ranking]')?.dataset.ranking;
    if (!kind) return;
    openRankingModal(view, kind === 'course'
      ? { title: '강좌별 수강인원', subtitle: '수강 신청 건수', items: rankingData.course, unit: '명' }
      : { title: '시험별 응시인원', subtitle: '응시자 수', items: rankingData.exam, unit: '명' });
  };
  view.addEventListener('click', onMore);

  // Apex adds some chrome around the requested height; after drawing, take any remaining page overflow
  // off the charts (45% trend / 55% ranked) so the page ends exactly at the viewport.
  const applyHeights = async (h) => {
    await Promise.all(drawn.map(([chart]) => chart.ready));
    await Promise.all(drawn.map(([chart, kind]) => chart.updateOptions({ chart: { height: h[kind] } }, false, false)));
  };
  const settle = async () => {
    const h = chartHeights();
    await applyHeights(h);
    for (let pass = 0; pass < 3; pass++) {
      const over = document.documentElement.scrollHeight - window.innerHeight;
      if (over <= 0) break;
      const compact = charts.classList.contains('compact'); // one row: every chart carries the full overflow
      h.trend = Math.max(150, h.trend - Math.ceil(compact ? over : over * 0.45));
      h.ranked = Math.max(150, h.ranked - Math.ceil(compact ? over : over * 0.55));
      await applyHeights(h);
    }
  };
  settle();

  let timer = null;
  const onResize = () => {
    clearTimeout(timer);
    timer = setTimeout(settle, 150);
  };
  window.addEventListener('resize', onResize);
  return () => { window.removeEventListener('resize', onResize); view.removeEventListener('click', onMore); clearTimeout(timer); drawn.forEach(([c]) => c.destroy()); };
}

function show(box, result, draw) {
  box.classList.remove('loading');
  if (result.status !== 'fulfilled') {
    box.className = 'error-box';
    box.textContent = result.reason?.message || '불러오지 못했습니다.';
    return;
  }
  box.textContent = '';
  draw(box, result.value);
}
