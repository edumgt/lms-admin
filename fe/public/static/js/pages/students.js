import { api } from '../api.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';

function studentValue(value) {
  return esc(value === null || value === undefined || value === '' ? '-' : String(value));
}

function historyTable(rows, columns) {
  if (!rows.length) return '<div class="student-modal__empty">데이터가 없습니다.</div>';
  return `<div class="student-modal__table-wrap"><table><thead><tr>${columns.map((column) => `<th>${esc(column.label)}</th>`).join('')}</tr></thead><tbody>${rows.map((row) =>
    `<tr>${columns.map((column) => `<td title="${studentValue(column.value(row))}">${studentValue(column.value(row))}</td>`).join('')}</tr>`).join('')}</tbody></table></div>`;
}

async function openStudentDetail(row) {
  const modal = document.createElement('div');
  modal.className = 'student-modal';
  modal.innerHTML = `<div class="student-modal__backdrop" data-close></div><section class="student-modal__panel" role="dialog" aria-modal="true" aria-label="수강생 상세"><header class="student-modal__head"><div><h2>수강생 상세</h2><p>${studentValue(row.username)} · ${studentValue(row.userid)}</p></div><div class="student-modal__head-actions"><button type="button" class="btn btn-primary" data-edit>마이페이지 상세 보기</button><button type="button" class="student-modal__close" aria-label="닫기" data-close>×</button></div></header><div class="student-modal__body"><div class="student-modal__empty">상세 정보를 불러오는 중입니다.</div></div></section>`;
  document.body.append(modal);
  const close = () => { document.removeEventListener('keydown', onKey); modal.remove(); };
  const onKey = (event) => { if (event.key === 'Escape') close(); };
  document.addEventListener('keydown', onKey);
  modal.addEventListener('click', (event) => {
    if (event.target.closest('[data-close]')) close();
    if (event.target.closest('[data-edit]')) { close(); window.location.hash = `#/students/${encodeURIComponent(row.userid)}`; }
  });

  try {
    const data = await api.get('/api/screens/studentRead', { userid: row.userid });
    const student = data.objects?.cvo || row;
    const groups = [
      { title: '기본 정보', rows: [['아이디', student.userid], ['회원명', student.username], ['출생연도', student.birthday], ['수신 동의', student.memo === 'Y' ? '동의' : '미동의']] },
      { title: '연락 정보', rows: [['연락처', student.mobile], ['이메일', student.email], ['학부모 휴대폰', student.job]] },
      { title: '학적 · 메모', rows: [['학교', student.addinfo3], ['학년', student.addinfo4], ['반', student.addinfo5], ['비고', student.post]] },
    ];
    const activities = data.lists?.lmsActivity || [];
    const courses = data.lists?.suclist || [];
    const exams = data.lists?.examlist || [];
    modal.querySelector('.student-modal__body').innerHTML = `
      <div class="student-modal__sections">${groups.map((group) => `<section class="student-modal__section"><h3>${group.title}</h3><dl class="student-modal__kv">${group.rows.map(([label, value]) => `<dt>${label}</dt><dd title="${studentValue(value)}">${studentValue(value)}</dd>`).join('')}</dl></section>`).join('')}</div>
      <div class="student-modal__tabs" role="tablist">${activities.length ? `<button type="button" class="active" data-tab="activity" aria-selected="true">학원 활동 (${activities.length})</button>` : ''}<button type="button" class="${activities.length ? '' : 'active'}" data-tab="courses" aria-selected="${!activities.length}">온라인 수강 (${courses.length})</button><button type="button" data-tab="exams" aria-selected="false">온라인 응시 (${exams.length})</button></div>
      ${activities.length ? `<div data-panel="activity">${historyTable(activities, [{ label: '일자', value: (r) => r.activityDate }, { label: '구분', value: (r) => r.category }, { label: '활동', value: (r) => r.activity }, { label: '결과', value: (r) => r.result }])}</div>` : ''}
      <div data-panel="courses" ${activities.length ? 'hidden' : ''}>${historyTable(courses, [{ label: '강좌', value: (r) => r.lecname }, { label: '강의', value: (r) => r.movname }, { label: '진도', value: (r) => r.total }, { label: '최근 수강일시', value: (r) => fmt.datetime(r.wdate) }])}</div>
      <div data-panel="exams" hidden>${historyTable(exams, [{ label: '시험 코드', value: (r) => r.testcode }, { label: '회차', value: (r) => r.subidx }, { label: '점수', value: (r) => r.totalpoint }])}</div>`;
    modal.querySelectorAll('[data-tab]').forEach((button) => button.addEventListener('click', () => {
      const selected = button.dataset.tab;
      modal.querySelectorAll('[data-tab]').forEach((tab) => { const active = tab === button; tab.classList.toggle('active', active); tab.setAttribute('aria-selected', String(active)); });
      modal.querySelectorAll('[data-panel]').forEach((panel) => { panel.hidden = panel.dataset.panel !== selected; });
    }));
  } catch (error) {
    modal.querySelector('.student-modal__body').innerHTML = `<div class="student-modal__empty">${esc(error.message || '상세 정보를 불러오지 못했습니다.')}</div>`;
  }
}

export function renderStudents(view) {
  const state = { page: 1, username: '', userid: '', signout: '회원' };

  view.innerHTML = `
    <div class="page-head">
      <div><h1>수강생 관리</h1><p>행을 클릭하면 상세 정보를 팝업으로 확인합니다.</p></div>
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
    onRowClicked: openStudentDetail,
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
