// AG Grid Community wrapper used by every list screen: Korean overlays, app theme, server-side paging bar,
// and fit-to-screen sizing (the grid reaches the bottom of the viewport without a page scrollbar).
import { el, fmt } from './dom.js';

const ROW_H = 44;
const HEADER_H = 44;
const GRID_BORDER = 2;
const PAGER_BLOCK = 16 + 34; // .pager margin-top + button height
const MIN_ROWS = 5;
const MIN_FILL_H = 200;

const LOCALE_TEXT = {
  noRowsToShow: '데이터가 없습니다.',
  loadingOoo: '불러오는 중…',
  page: '페이지', of: '/', to: '-', more: '더보기',
  sortAscending: '오름차순 정렬', sortDescending: '내림차순 정렬',
  pinColumn: '열 고정', autosizeThiscolumn: '열 너비 자동', resetColumns: '열 초기화',
};

/**
 * @param {HTMLElement} container
 * @param {object} opts
 * @param {Array} opts.columnDefs   AG Grid column definitions
 * @param {Function} [opts.onRowClicked] (row) => void
 * @param {Function} [opts.onPage]  (page) => void   enables the pager (server-side paging)
 * @param {Function} [opts.onPageSize] (size) => void called when a resize changes how many rows fit
 *
 * Paged grids (onPage) size the PAGE to the screen: read `pageSize` and request that many rows.
 * Other grids get a fixed height that fills the remaining space and scroll inside the grid.
 */
export function createDataGrid(container, { columnDefs, onRowClicked, onPage, onPageSize, gridOptions = {} }) {
  const gridEl = el('<div class="ag-theme-quartz"></div>');
  const pagerEl = el('<div class="pager"></div>');
  container.append(gridEl, pagerEl);
  const paged = typeof onPage === 'function';

  /** Viewport space left for the grid + pager, below the grid's top edge. */
  function availableHeight() {
    const px = (e, prop) => (e ? parseFloat(getComputedStyle(e)[prop]) || 0 : 0);
    const content = gridEl.closest('.content');
    const card = gridEl.closest('.card');
    const top = gridEl.getBoundingClientRect().top + window.scrollY;
    return window.innerHeight - top - PAGER_BLOCK
      - px(card, 'paddingBottom') - px(card, 'borderBottomWidth') - px(content, 'paddingBottom');
  }
  const fitRows = () => Math.max(MIN_ROWS, Math.floor((availableHeight() - HEADER_H - GRID_BORDER) / ROW_H));
  const fitHeight = () => Math.max(MIN_FILL_H, Math.floor(availableHeight()));

  let pageSize = paged ? fitRows() : 0;
  if (!paged) gridEl.style.height = `${fitHeight()}px`;

  const api = window.agGrid.createGrid(gridEl, {
    columnDefs,
    rowData: [],
    domLayout: paged ? 'autoHeight' : 'normal',
    defaultColDef: { resizable: true, sortable: true, filter: false, minWidth: 80, suppressHeaderMenuButton: true },
    autoSizeStrategy: { type: 'fitGridWidth' },
    localeText: LOCALE_TEXT,
    suppressCellFocus: true,
    rowHeight: 44,
    headerHeight: 44,
    onRowClicked: onRowClicked ? (e) => onRowClicked(e.data) : undefined,
    getRowStyle: onRowClicked ? () => ({ cursor: 'pointer' }) : undefined,
    ...gridOptions,
  });

  function renderPager({ page, totalPages, totalItems }) {
    if (!onPage) {
      pagerEl.innerHTML = `<span class="info">총 ${fmt.number(totalItems ?? 0)}건</span>`;
      return;
    }
    const total = Math.max(totalPages || 0, 1);
    const start = Math.floor((page - 1) / 10) * 10 + 1;
    const end = Math.min(start + 9, total);
    const btn = (label, target, { current = false, disabled = false, aria } = {}) =>
      `<button type="button" data-page="${target}" ${current ? 'class="current" aria-current="page"' : ''}
               ${disabled ? 'disabled' : ''} ${aria ? `aria-label="${aria}"` : ''}>${label}</button>`;
    let html = btn('«', 1, { disabled: page <= 1, aria: '첫 페이지' })
      + btn('‹', page - 1, { disabled: page <= 1, aria: '이전 페이지' });
    for (let p = start; p <= end; p++) html += btn(p, p, { current: p === page });
    html += btn('›', page + 1, { disabled: page >= total, aria: '다음 페이지' })
      + btn('»', total, { disabled: page >= total, aria: '마지막 페이지' })
      + `<span class="info">총 ${fmt.number(totalItems)}건</span>`;
    pagerEl.innerHTML = html;
  }

  pagerEl.addEventListener('click', (e) => {
    const b = e.target.closest('button[data-page]');
    if (b && !b.disabled) onPage(Number(b.dataset.page));
  });

  let resizeTimer = null;
  function onResize() {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(() => {
      if (!paged) {
        gridEl.style.height = `${fitHeight()}px`;
        return;
      }
      const next = fitRows();
      if (next !== pageSize) {
        pageSize = next;
        onPageSize?.(next);
      }
    }, 150);
  }
  window.addEventListener('resize', onResize);

  return {
    api,
    /** Re-measure after content above the grid changed height (e.g. a chart finished drawing). */
    refit() {
      if (paged) { onResize(); return; }
      gridEl.style.height = `${fitHeight()}px`;
    },
    /** Rows per page that fit the screen (paged grids only). */
    get pageSize() { return pageSize; },
    loading() { api.setGridOption('loading', true); },
    /** Shows a message inside the empty grid (e.g. no permission) instead of a popup. */
    showMessage(message) {
      // Set the template before the overlay shows: AG Grid does not repaint an overlay already on screen.
      api.setGridOption('overlayNoRowsTemplate', `<span class="grid-message">${message.replace(/[&<>"']/g, '')}</span>`);
      api.setGridOption('loading', false);
      api.setGridOption('rowData', []);
      api.hideOverlay();
      api.showNoRowsOverlay();
      renderPager({ page: 1, totalPages: 1, totalItems: 0 });
    },
    /** rows: array; paging: { page, totalPages, totalItems } */
    setData(rows, paging = { page: 1, totalPages: 1, totalItems: rows.length }) {
      api.setGridOption('overlayNoRowsTemplate', `<span class="grid-message">${LOCALE_TEXT.noRowsToShow}</span>`);
      api.setGridOption('loading', false);
      api.setGridOption('rowData', rows);
      renderPager(paging);
    },
    destroy() {
      window.removeEventListener('resize', onResize);
      clearTimeout(resizeTimer);
      api.destroy();
    },
  };
}

/** Row number column (#) that continues across pages. */
export function rowNumberCol(getOffset) {
  return {
    headerName: '#', width: 70, maxWidth: 80, sortable: false, resizable: false, cellClass: 'num',
    valueGetter: (p) => getOffset() + p.node.rowIndex + 1,
  };
}
