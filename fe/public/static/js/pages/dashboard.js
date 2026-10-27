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
    <div class="card"><h2>월별 매출 추이</h2><p class="sub">세금계산서 기준 월 합계</p><div id="c-trend" class="loading">불러오는 중…</div></div>
    <div class="grid-2" style="margin-top:20px">
      <div class="card"><h2>강좌별 수강인원</h2><p class="sub">수강 신청 건수</p><div id="c-course" class="loading">불러오는 중…</div></div>
      <div class="card"><h2>시험별 응시인원</h2><p class="sub">응시자 수</p><div id="c-exam" class="loading">불러오는 중…</div></div>
    </div>`;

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

  show(view.querySelector('#c-trend'), sales, (box, d) =>
    monthlyLine(box, [{ name: '매출', data: d.taxSales.map((r) => ({ x: r.month, y: r.amount })) }]));
  show(view.querySelector('#c-course'), courses, (box, d) =>
    rankedBars(box, d.items.map((r) => ({ label: r.course || '(미지정)', value: r.count })), { unit: '명' }));
  show(view.querySelector('#c-exam'), exams, (box, d) =>
    rankedBars(box, d.items.map((r) => ({ label: r.exam || '(미지정)', value: r.count })), { unit: '명' }));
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
