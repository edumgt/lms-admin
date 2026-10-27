import { api } from '../api.js';
import { monthlyLine, rankedBars } from '../charts.js';
import { esc, fmt } from '../dom.js';

const TILES = [
  { key: 'members', label: '수강회원', unit: '명' },
  { key: 'orders', label: '결제/신청', unit: '건' },
  { key: 'courses', label: '개설강좌', unit: '개' },
  { key: 'bookSales', label: '교재매출', unit: '원' },
  { key: 'courseSales', label: '강좌매출', unit: '원' },
  { key: 'monthSales', label: '최근 3개월 강좌매출', unit: '원' },
];

export async function renderDashboard(view) {
  view.innerHTML = `
    <div class="page-head"><div><h1>대시보드</h1><p>운영 현황 요약</p></div></div>
    <div class="stats">${TILES.map((t) => `
      <div class="stat" data-key="${t.key}"><div class="k">${t.label}</div><div class="v">–</div></div>`).join('')}
    </div>
    <div class="dash-charts">
      <div class="card"><h2>월별 매출 추이</h2><p class="sub">세금계산서 기준 월 합계</p><div id="c-trend" class="loading">불러오는 중…</div></div>
      <div class="grid-2">
        <div class="card"><h2>강좌별 수강인원</h2><p class="sub">수강 신청 건수</p><div id="c-course" class="loading">불러오는 중…</div></div>
        <div class="card"><h2>시험별 응시인원</h2><p class="sub">응시자 수</p><div id="c-exam" class="loading">불러오는 중…</div></div>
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

  if (dash.status === 'fulfilled') {
    TILES.forEach((t) => {
      const v = dash.value.summary[t.key];
      view.querySelector(`[data-key="${t.key}"] .v`).innerHTML = `${esc(fmt.number(v))}<small>${t.unit}</small>`;
    });
  }

  const drawn = [];
  show(view.querySelector('#c-trend'), sales, (box, d) =>
    drawn.push([monthlyLine(box, [{ name: '매출', data: d.taxSales.map((r) => ({ x: r.month, y: r.amount })) }], { height: heights.trend }), 'trend']));
  show(view.querySelector('#c-course'), courses, (box, d) =>
    drawn.push([rankedBars(box, d.items.map((r) => ({ label: r.course || '(미지정)', value: r.count })), { unit: '명', height: heights.ranked }), 'ranked']));
  show(view.querySelector('#c-exam'), exams, (box, d) =>
    drawn.push([rankedBars(box, d.items.map((r) => ({ label: r.exam || '(미지정)', value: r.count })), { unit: '명', height: heights.ranked }), 'ranked']));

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
  return () => { window.removeEventListener('resize', onResize); clearTimeout(timer); drawn.forEach(([c]) => c.destroy()); };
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
