// 통/집계 screens: an ApexCharts chart next to the same data in an AG Grid table, both sized to the screen.
import { api } from '../api.js';
import { monthlyLine, rankedBars } from '../charts.js';
import { fmt } from '../dom.js';
import { createDataGrid } from '../grid.js';

const MIN_CHART_H = 280;

function frame(view, title, sub, chartTitle) {
  view.innerHTML = `
    <div class="page-head"><div><h1>${title}</h1><p>${sub}</p></div></div>
    <div class="split split--stats">
      <div class="card"><h2 id="chart-title">${chartTitle}</h2><div id="chart" class="chart-surface loading">불러오는 중…</div></div>
      <div class="card"><h2>전체 데이터</h2><div id="grid"></div></div>
    </div>`;
  // extra: px ApexCharts adds around the requested height (measured after the first draw)
  return { chart: view.querySelector('#chart'), chartTitle: view.querySelector('#chart-title'), grid: view.querySelector('#grid'), split: view.querySelector('.split'), extra: 0 };
}

/** Chart height that ends at the viewport bottom when chart and table sit side by side; null when stacked. */
function fitChartHeight(box) {
  if (getComputedStyle(box.split).gridTemplateColumns.split(' ').length < 2) return null;
  const px = (e, prop) => parseFloat(getComputedStyle(e)[prop]) || 0;
  const card = box.chart.closest('.card');
  const content = box.chart.closest('.content');
  const top = box.chart.getBoundingClientRect().top;
  const h = window.innerHeight - top - px(card, 'paddingBottom') - px(card, 'borderBottomWidth') - px(content, 'paddingBottom');
  return Math.max(MIN_CHART_H, Math.floor(h - box.extra));
}

/** After the first draw, measure Apex's overhead and shrink the chart so the card ends at the viewport bottom. */
async function settleChart(box, chart, requested) {
  await chart.ready;
  if (requested == null) return;
  box.extra = Math.max(0, box.chart.offsetHeight - requested);
  if (box.extra > 0) await chart.updateOptions({ chart: { height: fitChartHeight(box) } }, false, false);
}

/** Keeps the chart fitted on window resize; returns a cleanup function. */
function keepChartFitted(box, chart, fallbackHeight) {
  let timer = null;
  const onResize = () => {
    clearTimeout(timer);
    timer = setTimeout(() => chart.updateOptions({ chart: { height: fitChartHeight(box) ?? fallbackHeight } }, false, false), 150);
  };
  window.addEventListener('resize', onResize);
  return () => { window.removeEventListener('resize', onResize); clearTimeout(timer); };
}

function fail(box, err) {
  box.chart.className = 'error-box';
  box.chart.textContent = err.message;
}

export async function renderMonthlyStats(view) {
  const box = frame(view, '월별 추이', '월별 매출 합계 (세금계산서 기준 / 주문 기준)', '월별 매출');
  const grid = createDataGrid(box.grid, {
    clientPaging: true,
    columnDefs: [
      { headerName: '월', field: 'month', width: 110, sort: 'desc' },
      { headerName: '세금계산서', field: 'tax', flex: 1, minWidth: 130, valueFormatter: (p) => (p.value == null ? '-' : fmt.won(p.value)), cellClass: ['num', 'ag-right-aligned-cell'], type: 'rightAligned' },
      { headerName: '주문', field: 'order', flex: 1, minWidth: 110, valueFormatter: (p) => (p.value == null ? '-' : fmt.won(p.value)), cellClass: ['num', 'ag-right-aligned-cell'], type: 'rightAligned' },
    ],
  });
  let stopFit = null;
  try {
    const d = await api.get('/api/stats/monthly-sales');
    box.chart.className = 'chart-surface';
    const fitted = fitChartHeight(box);
    const chart = monthlyLine(box.chart, [
      { name: '세금계산서', data: d.taxSales.map((r) => ({ x: r.month, y: r.amount })) },
      { name: '주문', data: d.orderSales.map((r) => ({ x: r.month, y: r.amount })) },
    ], { height: fitted ?? 360 });
    stopFit = keepChartFitted(box, chart, 360);

    const rows = new Map();
    d.taxSales.forEach((r) => rows.set(r.month, { month: r.month, tax: r.amount, order: null }));
    d.orderSales.forEach((r) => rows.set(r.month, { ...(rows.get(r.month) || { month: r.month, tax: null }), order: r.amount }));
    grid.setData([...rows.values()]);
    await settleChart(box, chart, fitted);
    grid.refit();
  } catch (err) {
    fail(box, err);
  }
  return () => { stopFit?.(); grid.destroy(); };
}

function rankedScreen(title, sub, endpoint, labelKey, labelHeader) {
  return async (view) => {
    const box = frame(view, title, sub, title);
    const grid = createDataGrid(box.grid, {
      clientPaging: true,
      columnDefs: [
        { headerName: labelHeader, field: 'label', flex: 1, minWidth: 180, tooltipField: 'label' },
        { headerName: '인원', field: 'value', width: 100, valueFormatter: (p) => `${fmt.number(p.value)}명`, cellClass: ['num', 'ag-right-aligned-cell'], type: 'rightAligned', sort: 'desc' },
      ],
    });
    let stopFit = null;
    try {
      const d = await api.get(endpoint);
      const items = d.items.map((r) => ({ label: r[labelKey] || '(미지정)', value: r.count }));
      const chartItems = [...items].sort((a, b) => b.value - a.value).slice(0, 10);
      box.chartTitle.textContent = `${title} 상위 ${chartItems.length}개`;
      box.chart.className = 'chart-surface';
      const fitted = fitChartHeight(box);
      const chart = rankedBars(box.chart, chartItems, { unit: '명', height: fitted ?? undefined });
      stopFit = keepChartFitted(box, chart, Math.max(160, chartItems.length * 34 + 60));
      grid.setData(items);
      await settleChart(box, chart, fitted);
      grid.refit();
    } catch (err) {
      fail(box, err);
    }
    return () => { stopFit?.(); grid.destroy(); };
  };
}

export const renderCourseStats = rankedScreen('강좌별 수강인원', '강좌별 수강 신청 건수', '/api/stats/course-enrollment', 'course', '강좌');
export const renderExamStats = rankedScreen('시험별 응시인원', '시험별 응시자 수', '/api/stats/exam-takers', 'exam', '시험');
