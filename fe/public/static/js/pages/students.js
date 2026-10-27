import { api } from '../api.js';
import { fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';

export function renderStudents(view) {
  const state = { page: 1, username: '', userid: '', signout: '회원' };

  view.innerHTML = `
    <div class="page-head">
      <div><h1>수강생 관리</h1><p>행을 클릭하면 상세 화면(기존)으로 이동합니다.</p></div>
      <button class="btn btn-neutral" type="button" data-legacy="studentList">기존 화면에서 관리</button>
    </div>
    <div class="card">
      <form class="toolbar">
        <label for="f-signout">구분</label>
        <select id="f-signout" class="select" name="signout">
          <option value="회원">회원</option>
          <option value="탈퇴">탈퇴</option>
        </select>
        <input class="input" name="username" placeholder="이름" aria-label="이름">
        <input class="input" name="userid" placeholder="아이디" aria-label="아이디">
        <button class="btn btn-primary" type="submit">검색</button>
        <button class="btn btn-neutral" type="reset">초기화</button>
      </form>
      <div id="grid"></div>
    </div>`;

  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => (state.page - 1) * state.size),
      { headerName: '구분', field: 'signout', minWidth: 80 },
      { headerName: '아이디', field: 'userid', minWidth: 150, cellClass: 'cell-link' },
      { headerName: '이름', field: 'username', minWidth: 110 },
      { headerName: '가입일', field: 'regdate', valueFormatter: (p) => fmt.date(p.value), minWidth: 120 },
      { headerName: '이메일', field: 'email', minWidth: 180, tooltipField: 'email' },
      { headerName: '전화', field: 'mobile', minWidth: 120 },
      { headerName: 'SNS', field: 'sns', minWidth: 80 },
      { headerName: '최근접속일', field: 'lastLogin', valueFormatter: (p) => fmt.datetime(p.value), minWidth: 150 },
    ],
    onRowClicked: (row) => { window.location.hash = `#/students/${encodeURIComponent(row.userid)}`; },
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
    Object.assign(state, {
      page: 1,
      signout: form.signout.value,
      username: form.username.value.trim(),
      userid: form.userid.value.trim(),
    });
    load();
  });
  form.addEventListener('reset', () => setTimeout(() => form.requestSubmit(), 0));
  view.querySelector('[data-legacy]').addEventListener('click', () => api.openLegacy('studentList'));

  async function load() {
    grid.loading();
    try {
      const data = await api.get('/api/students', state);
      grid.setData(data.items, data);
    } catch (err) {
      grid.showMessage(err.message);
    }
  }

  load();
  return () => grid.destroy();
}
