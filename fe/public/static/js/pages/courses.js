import { api } from '../api.js';
import { fmt } from '../dom.js';
import { createDataGrid, flagCol, rowNumberCol, thumbnailCol } from '../grid.js';

export function renderCourses(view) {
  const state = { page: 1, title: '' };

  view.innerHTML = `
    <div class="page-head">
      <div><h1>강좌정보관리</h1><p>행을 클릭하면 상세 화면(기존)으로 이동합니다.</p></div>
      <div class="toolbar" style="margin:0">
        <button class="btn btn-neutral" type="button" data-legacy="courseList">기존 화면에서 관리</button>
        <button class="btn btn-primary" type="button" data-legacy="courseForm">신규 강좌</button>
      </div>
    </div>
    <div class="card">
      <form class="toolbar">
        <input class="input" name="title" placeholder="강좌명" aria-label="강좌명" style="min-width:260px">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
      </form>
      <div id="grid"></div>
    </div>`;

  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      thumbnailCol({ headerName: '배너', src: (r) => r.bannerImage && `/admin/data/lecimg/${encodeURIComponent(r.bannerImage)}`, alt: (r) => r.title }),
      { headerName: '강좌명', field: 'title', flex: 1, minWidth: 280, cellClass: 'cell-link', tooltipField: 'title' },
      { headerName: '등록일자', field: 'wdate', valueFormatter: (p) => fmt.date(p.value), minWidth: 120 },
      flagCol('visible', '노출'),
    ],
    gridOptions: { rowHeight: 60 },
    onRowClicked: (row) => api.openLegacy(`courseRead?sn=${encodeURIComponent(row.sn)}`),
    onPage: (p) => { state.page = p; load(); },
    onPageSize: (size) => {
      // Keep the first visible row on screen when the page size changes.
      state.page = Math.floor(((state.page - 1) * state.size) / size) + 1;
      state.size = size;
      load();
    },
  });
  state.size = grid.pageSize;

  const form = view.querySelector('form');
  form.addEventListener('submit', (e) => {
    e.preventDefault();
    Object.assign(state, { page: 1, title: form.title.value.trim() });
    load();
  });
  form.addEventListener('reset', () => setTimeout(() => form.requestSubmit(), 0));
  view.querySelectorAll('[data-legacy]').forEach((b) =>
    b.addEventListener('click', () => api.openLegacy(b.dataset.legacy)));

  async function load() {
    grid.loading();
    try {
      const data = await api.get('/api/courses', state);
      grid.setData(data.items, data);
    } catch (err) {
      grid.showMessage(err.message);
    }
  }

  load();
  return () => grid.destroy();
}
