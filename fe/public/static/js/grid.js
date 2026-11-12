// AG Grid Community wrapper used by every list screen: Korean overlays, app theme, server-side paging bar,
// and fit-to-screen sizing (the grid reaches the bottom of the viewport without a page scrollbar).
import { el, fmt } from './dom.js';
import { downloadXlsx } from './xlsx.js';

const ROW_H = 44;
const HEADER_H = 44;
const GRID_BORDER = 4;
const VIEWPORT_GUARD = 4;
const fittedContentCounts = new WeakMap();

function markFittedContent(content, change) {
  if (!content) return;
  const count = Math.max(0, (fittedContentCounts.get(content) || 0) + change);
  fittedContentCounts.set(content, count);
  content.classList.toggle('grid-fit-content', count > 0);
}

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
 * @param {boolean} [opts.clientPaging] the API returns every row at once; page them in the browser
 *
 * Paged grids (onPage or clientPaging) size the PAGE and the grid to the screen:
 *  - onPage: server-side paging — read `pageSize` and request that many rows.
 *  - clientPaging: pass all rows to setData(); the grid shows as many as fit and the pager flips through them
 *    (sorting still applies to the whole list).
 * Other grids get a fixed height that fills the remaining space and scroll inside the grid.
 */
export function createDataGrid(container, { columnDefs, onRowClicked, onPage, onPageSize, clientPaging = false, gridOptions = {} }) {
  const exportBar = el(`<div class="grid-export-bar"><button type="button" class="grid-export-button" aria-label="엑셀 다운로드" title="엑셀 다운로드">
    <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M8 13l5 5m0-5-5 5"/></svg>
    <span>엑셀 다운로드</span></button></div>`);
  const exportButton = exportBar.querySelector('button');
  const gridEl = el('<div class="ag-theme-quartz"></div>');
  const pagerEl = el('<div class="pager"></div>');
  // A search form directly above the grid shares its row with the export action.
  // Keep a separate export bar on screens that have no search form.
  const filterBar = container.previousElementSibling?.matches('form.toolbar') ? container.previousElementSibling : null;
  if (filterBar) {
    filterBar.classList.add('grid-filter-toolbar');
    filterBar.append(exportButton);
    container.append(gridEl, pagerEl);
  } else container.append(exportBar, gridEl, pagerEl);
  const paged = clientPaging || typeof onPage === 'function';
  const contentEl = container.closest('.content');
  if (paged) markFittedContent(contentEl, 1);
  if (typeof onPage === 'function') {
    exportButton.title = '현재 페이지 엑셀 다운로드';
    exportButton.setAttribute('aria-label', exportButton.title);
  }
  exportButton.disabled = true;
  const rowH = gridOptions.rowHeight || ROW_H;

  /** Viewport space left for the grid after the actual pager and page gutters. */
  function availableHeight() {
    const px = (e, prop) => (e ? parseFloat(getComputedStyle(e)[prop]) || 0 : 0);
    const card = gridEl.closest('.card');
    // getBoundingClientRect is already viewport-relative.  Adding scrollY made
    // paged grids increasingly optimistic after any page movement, which was
    // the cause of the unnecessary document scrollbar.
    const top = gridEl.getBoundingClientRect().top;
    return window.innerHeight - top - pagerEl.getBoundingClientRect().height - px(pagerEl, 'marginTop')
      - px(card, 'paddingBottom') - px(card, 'borderBottomWidth') - px(contentEl, 'paddingBottom')
      - VIEWPORT_GUARD;
  }
  const fitHeight = () => Math.max(HEADER_H + rowH + GRID_BORDER, Math.floor(availableHeight()));
  const fitRows = () => Math.max(1, Math.floor((fitHeight() - HEADER_H - GRID_BORDER) / rowH));

  let pageSize = paged ? fitRows() : 0;
  gridEl.style.height = `${fitHeight()}px`;

  let gridReady = false; // AG Grid fires pagination events while it is still being created
  const api = window.agGrid.createGrid(gridEl, {
    columnDefs,
    rowData: [],
    domLayout: 'normal',
    defaultColDef: { resizable: true, sortable: true, filter: false, minWidth: 80, suppressHeaderMenuButton: true },
    autoSizeStrategy: { type: 'fitGridWidth' },
    localeText: LOCALE_TEXT,
    suppressCellFocus: true,
    rowHeight: 44,
    headerHeight: 44,
    onRowClicked: onRowClicked ? (e) => onRowClicked(e.data) : undefined,
    getRowStyle: onRowClicked ? () => ({ cursor: 'pointer' }) : undefined,
    ...(clientPaging ? {
      pagination: true, paginationPageSize: pageSize, paginationPageSizeSelector: false, suppressPaginationPanel: true,
      onPaginationChanged: () => renderClientPager(),
    } : {}),
    ...gridOptions,
  });

  gridReady = true;

  /** clientPaging: our pager mirrors AG Grid's own pagination state. */
  function renderClientPager() {
    if (!clientPaging || !gridReady) return;
    renderPager({ page: api.paginationGetCurrentPage() + 1, totalPages: api.paginationGetTotalPages(), totalItems: api.paginationGetRowCount() });
  }

  function renderPager({ page, totalPages, totalItems }) {
    if (!paged) {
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
    if (!b || b.disabled) return;
    if (clientPaging) api.paginationGoToPage(Number(b.dataset.page) - 1);
    else onPage(Number(b.dataset.page));
  });

  exportButton.addEventListener('click', () => {
    const columns = api.getAllDisplayedColumns().filter((column) => {
      const def = column.getColDef();
      return !def.suppressExcelExport && (def.field || def.valueGetter);
    });
    if (!columns.length) return;
    const headers = columns.map((column) => column.getColDef().headerName || api.getDisplayNameForColumn(column) || column.getColId());
    const rows = [];
    api.forEachNodeAfterFilterAndSort((node) => {
      if (!node.data) return;
      rows.push(columns.map((column) => {
        const def = column.getColDef();
        const value = api.getValue(column, node);
        const params = { value, data: node.data, node, column, colDef: def, api };
        let result = value;
        if (typeof def.valueFormatter === 'function') result = def.valueFormatter(params);
        else if (typeof def.cellRenderer === 'function') {
          const rendered = def.cellRenderer(params);
          if (rendered instanceof Node) result = rendered.textContent;
          else if (typeof rendered === 'string' && rendered.includes('<')) {
            const text = document.createElement('div');
            text.innerHTML = rendered.replace(/<\/(?:span|div|p|br|button)>/gi, ' ');
            result = text.textContent;
          } else if (rendered != null) result = rendered;
        }
        return typeof result === 'object' && result !== null ? JSON.stringify(result) : String(result ?? '').replace(/\s+/g, ' ').trim();
      }));
    });
    const pageTitle = container.closest('.content')?.querySelector('.page-head h1')?.textContent?.trim() || '관리자 목록';
    const section = container.closest('.card')?.querySelector('h2')?.textContent?.trim();
    const title = section && section !== pageTitle ? `${pageTitle}_${section}` : pageTitle;
    const safeTitle = title.replace(/[\\/:*?"<>|]/g, '_').slice(0, 80);
    const stamp = new Date().toLocaleString('sv-SE', { timeZone: 'Asia/Seoul' }).replace(/[ :-]/g, '').slice(0, 12);
    downloadXlsx(headers, rows, `${safeTitle}_${stamp}.xlsx`, safeTitle);
  });

  let resizeTimer = null;
  let destroyed = false;
  function refitNow() {
    if (destroyed) return;
    gridEl.style.height = `${fitHeight()}px`;
    if (!paged) return;
    const next = fitRows();
    if (next === pageSize) return;
    pageSize = next;
    if (clientPaging) {
      api.setGridOption('paginationPageSize', next);
      requestAnimationFrame(refitNow); // the page count can change the pager height
    } else onPageSize?.(next);
  }
  function onResize() {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(refitNow, 100);
  }
  window.addEventListener('resize', onResize);
  // KPI tiles and search controls may settle after the first list request.
  const layoutObserver = typeof ResizeObserver === 'function' ? new ResizeObserver(onResize) : null;
  [contentEl?.querySelector('.page-head'), filterBar].filter(Boolean).forEach((node) => layoutObserver?.observe(node));

  return {
    api,
    /** Re-measure after content above the grid changed height (e.g. a chart finished drawing). */
    refit: refitNow,
    /** Rows per page that fit the screen (paged grids only). */
    get pageSize() { return pageSize; },
    loading() { exportButton.disabled = true; api.setGridOption('loading', true); },
    /** Shows a message inside the empty grid (e.g. no permission) instead of a popup. */
    showMessage(message) {
      // Set the template before the overlay shows: AG Grid does not repaint an overlay already on screen.
      api.setGridOption('overlayNoRowsTemplate', `<span class="grid-message">${message.replace(/[&<>"']/g, '')}</span>`);
      api.setGridOption('loading', false);
      api.setGridOption('rowData', []);
      api.hideOverlay();
      api.showNoRowsOverlay();
      exportButton.disabled = true;
      renderPager({ page: 1, totalPages: 1, totalItems: 0 });
    },
    /** rows: array; paging: { page, totalPages, totalItems } */
    setData(rows, paging = { page: 1, totalPages: 1, totalItems: rows.length }) {
      api.setGridOption('overlayNoRowsTemplate', `<span class="grid-message">${LOCALE_TEXT.noRowsToShow}</span>`);
      api.setGridOption('loading', false);
      api.setGridOption('rowData', rows);
      exportButton.disabled = !rows.length;
      if (clientPaging) renderClientPager();
      else renderPager(paging);
      requestAnimationFrame(refitNow);
    },
    destroy() {
      destroyed = true;
      window.removeEventListener('resize', onResize);
      layoutObserver?.disconnect();
      clearTimeout(resizeTimer);
      if (paged) markFittedContent(contentEl, -1);
      if (filterBar) exportButton.remove();
      api.destroy();
    },
  };
}

/** Thumbnail cell: image from the upload folder, or a lettered tile when there is no image. */
export function thumbnailCol({ headerName = '이미지', src, alt, shape = 'wide' }) {
  const size = shape === 'cover' ? { w: 36, h: 48 } : { w: 72, h: 45 };
  return {
    headerName, width: size.w + 32, maxWidth: size.w + 40, sortable: false, resizable: false,
    cellClass: 'thumb-cell',
    cellRenderer: (p) => {
      if (!p.data) return '';
      const url = src(p.data);
      const label = (alt(p.data) || '?').trim();
      const tile = document.createElement('span');
      tile.className = `thumb thumb-${shape}`;
      tile.style.width = `${size.w}px`;
      tile.style.height = `${size.h}px`;
      tile.textContent = label.charAt(0);
      if (url) {
        const img = document.createElement('img');
        img.src = url;
        img.alt = label;
        img.loading = 'lazy';
        img.onerror = () => img.remove(); // keep the lettered tile
        tile.append(img);
      }
      return tile;
    },
  };
}

/** Y/N style flag rendered as a small pill. */
export function flagCol(field, headerName, { on = 'Y', onLabel = '노출', offLabel = '숨김' } = {}) {
  return {
    field, headerName, width: 100, maxWidth: 110,
    cellRenderer: (p) => {
      if (!p.data) return '';
      const yes = String(p.value ?? '').toUpperCase() === on;
      const pill = document.createElement('span');
      pill.className = `pill ${yes ? 'pill-on' : 'pill-off'}`;
      pill.textContent = yes ? onLabel : offLabel;
      return pill;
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
