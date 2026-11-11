// AG Grid Community wrapper used by every list screen: Korean overlays, app theme, server-side paging bar,
// and fit-to-screen sizing (the grid reaches the bottom of the viewport without a page scrollbar).
import { el, fmt } from './dom.js';

const ROW_H = 44;
const HEADER_H = 44;
const GRID_BORDER = 2;
// Pager margin/button, card breathing room and a small viewport guard.  The
// guard prevents one extra row from pushing the document into a vertical scroll
// bar when browser zoom/font metrics round up by a pixel or two.
const PAGER_BLOCK = 16 + 34 + 22;
const VIEWPORT_GUARD = 18;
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
 * @param {boolean} [opts.clientPaging] the API returns every row at once; page them in the browser
 *
 * Paged grids (onPage or clientPaging) size the PAGE to the screen so the document never scrolls:
 *  - onPage: server-side paging — read `pageSize` and request that many rows.
 *  - clientPaging: pass all rows to setData(); the grid shows as many as fit and the pager flips through them
 *    (sorting still applies to the whole list).
 * Other grids get a fixed height that fills the remaining space and scroll inside the grid.
 */
export function createDataGrid(container, { columnDefs, onRowClicked, onPage, onPageSize, clientPaging = false, gridOptions = {} }) {
  const gridEl = el('<div class="ag-theme-quartz"></div>');
  const pagerEl = el('<div class="pager"></div>');
  container.append(gridEl, pagerEl);
  const paged = clientPaging || typeof onPage === 'function';
  const rowH = gridOptions.rowHeight || ROW_H;

  /** Viewport space left for the grid + pager, below the grid's top edge. */
  function availableHeight() {
    const px = (e, prop) => (e ? parseFloat(getComputedStyle(e)[prop]) || 0 : 0);
    const content = gridEl.closest('.content');
    const card = gridEl.closest('.card');
    // getBoundingClientRect is already viewport-relative.  Adding scrollY made
    // paged grids increasingly optimistic after any page movement, which was
    // the cause of the unnecessary document scrollbar.
    const top = gridEl.getBoundingClientRect().top;
    return window.innerHeight - top - PAGER_BLOCK
      - px(card, 'paddingBottom') - px(card, 'borderBottomWidth') - px(content, 'paddingBottom')
      - VIEWPORT_GUARD;
  }
  const fitRows = () => Math.max(MIN_ROWS, Math.floor((availableHeight() - HEADER_H - GRID_BORDER) / rowH));
  const fitHeight = () => Math.max(MIN_FILL_H, Math.floor(availableHeight()));

  let pageSize = paged ? fitRows() : 0;
  if (!paged) gridEl.style.height = `${fitHeight()}px`;

  let gridReady = false; // AG Grid fires pagination events while it is still being created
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
        if (clientPaging) api.setGridOption('paginationPageSize', next);
        else onPageSize?.(next);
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
      if (clientPaging) {
        renderClientPager();
        // Pages often fill KPI tiles above the grid right after the data arrives, which moves the grid down:
        // re-measure once the layout settled so the page still fits the screen.
        requestAnimationFrame(() => {
          const next = fitRows();
          if (next !== pageSize) { pageSize = next; api.setGridOption('paginationPageSize', next); }
        });
      } else renderPager(paging);
    },
    destroy() {
      window.removeEventListener('resize', onResize);
      clearTimeout(resizeTimer);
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
