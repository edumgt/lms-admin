// ApexCharts presets for the theme-aware AI LMS interface.
import { fmt } from './dom.js';

// CSS custom properties keep an already-rendered SVG in sync when the shell
// switches theme. ApexCharts writes these values into SVG presentation
// attributes, where custom properties are resolved normally by the browser.
export const SERIES = ['var(--chart-series-primary)', 'var(--chart-series-secondary)'];
const INK_2 = 'var(--chart-ink)';
const INK_3 = 'var(--chart-ink-muted)';
const GRID = 'var(--chart-grid)';
const CHART_BG = 'var(--chart-bg)';

function base(height) {
  return {
    chart: {
      height,
      background: CHART_BG,
      fontFamily: 'Pretendard, sans-serif',
      foreColor: INK_3,
      toolbar: { show: false },
      zoom: { enabled: false },
      animations: { enabled: true, speed: 350 },
    },
    grid: { borderColor: GRID, strokeDashArray: 0, padding: { left: 8, right: 16 } },
    dataLabels: { enabled: false },
    legend: { show: false },
    states: { active: { filter: { type: 'none' } } },
    noData: { text: '데이터가 없습니다.', style: { color: INK_3, fontSize: '14px' } },
  };
}

function render(container, options) {
  container.innerHTML = '';
  const chart = new window.ApexCharts(container, options);
  // Measure axis labels with Pretendard, not the fallback font, or long labels get clipped.
  // `ready` resolves once the chart is drawn (layouts that depend on its height wait for it).
  chart.ready = (document.fonts ? document.fonts.ready : Promise.resolve()).then(() => chart.render());
  return chart;
}

/**
 * Line chart over months. series: [{ name, data: [{ x: 'YYYY-MM', y: number }] }]
 * One series -> no legend (the card title names it); two -> legend on top.
 */
export function monthlyLine(container, allSeries, { height = 320, valueFormatter = fmt.won, axisFormatter = fmt.compactWon } = {}) {
  const series = allSeries.filter((s) => s.data.length > 0);
  const months = [...new Set(series.flatMap((s) => s.data.map((d) => d.x)))].sort();
  const aligned = series.map((s) => {
    const byMonth = new Map(s.data.map((d) => [d.x, d.y]));
    return { name: s.name, data: months.map((m) => (byMonth.has(m) ? byMonth.get(m) : null)) };
  });
  return render(container, {
    ...base(height),
    chart: { ...base(height).chart, type: 'line' },
    series: aligned,
    colors: SERIES,
    stroke: { width: 2, curve: 'straight' },
    markers: { size: 4, strokeWidth: 2, strokeColors: 'var(--chart-marker-stroke)', hover: { size: 6 } },
    xaxis: {
      categories: months,
      axisBorder: { color: GRID }, axisTicks: { show: false },
      tooltip: { enabled: false },
      crosshairs: { show: true, stroke: { color: 'var(--chart-crosshair)', width: 1, dashArray: 3 } },
    },
    yaxis: { labels: { formatter: axisFormatter, style: { colors: INK_3 } }, min: 0, forceNiceScale: true },
    tooltip: { theme: 'dark', shared: true, intersect: false, y: { formatter: (v) => (v == null ? '-' : valueFormatter(v)) } },
    legend: { show: series.length > 1, position: 'top', horizontalAlign: 'left', fontWeight: 600, labels: { colors: INK_2 }, markers: { size: 6 } },
  });
}

/**
 * Horizontal bar chart for ranked categories (magnitude, single hue). items: [{ label, value }]
 * Value labels sit at the bar ends; long category names are truncated on the axis, full in the tooltip.
 */
export function rankedBars(container, items, { valueFormatter = fmt.number, unit = '', height: fixedHeight } = {}) {
  const sorted = [...items].sort((a, b) => b.value - a.value);
  const max = Math.max(1, ...sorted.map((i) => i.value));
  const height = fixedHeight ?? Math.max(160, sorted.length * 34 + 60);
  return render(container, {
    ...base(height),
    chart: { ...base(height).chart, type: 'bar' },
    series: [{ name: unit || '값', data: sorted.map((i) => i.value) }],
    colors: [SERIES[0]],
    plotOptions: {
      bar: { horizontal: true, barHeight: '62%', borderRadius: 4, borderRadiusApplication: 'end', dataLabels: { position: 'top' } },
    },
    dataLabels: {
      enabled: true,
      offsetX: 28,
      formatter: (v) => valueFormatter(v) + unit,
      style: { colors: [INK_2], fontSize: '12px', fontWeight: 600 },
    },
    xaxis: {
      categories: sorted.map((i) => i.label),
      labels: { formatter: (v) => valueFormatter(v), style: { colors: INK_3 } },
      axisBorder: { show: false }, axisTicks: { show: false },
    },
    yaxis: {
      max: Math.ceil(max * 1.15),
      labels: {
        maxWidth: 240,
        style: { colors: INK_2, fontSize: '13px' },
        formatter: (v) => (typeof v === 'string' && v.length > 14 ? v.slice(0, 13) + '…' : v),
      },
    },
    // Apex under-measures Korean category labels; reserve room so they are not clipped at the left edge.
    grid: { ...base(height).grid, padding: { left: 40, right: 24 }, xaxis: { lines: { show: true } }, yaxis: { lines: { show: false } } },
    tooltip: {
      theme: 'dark',
      y: { formatter: (v) => valueFormatter(v) + unit, title: { formatter: () => '' } },
      x: { formatter: (v, { dataPointIndex }) => sorted[dataPointIndex]?.label ?? v },
    },
  });
}


/** Radar chart for comparable question-attribute accuracy percentages. */
export function radarChart(container, labels, values, { height = 320, unit = '점', max, comparisonValues } = {}) {
  return render(container, {
    ...base(height),
    chart: { ...base(height).chart, type: 'radar' },
    series: [{ name: '선택한 응시자', data: values }, ...(comparisonValues ? [{ name: '시험 평균', data: comparisonValues }] : [])],
    colors: SERIES,
    fill: { opacity: 0.25 },
    stroke: { width: 2 },
    markers: { size: 4 },
    xaxis: { categories: labels, labels: { style: { colors: labels.map(() => INK_2), fontSize: '13px' } } },
    yaxis: { show: false, min: 0, ...(max == null ? {} : { max }) },
    tooltip: { y: { formatter: (v) => `${fmt.number(v)}${unit}` } },
    legend: { show: Boolean(comparisonValues), position: 'top', labels: { colors: INK_2 } },
  });
}
