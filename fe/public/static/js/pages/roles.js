// LMS 역할 관리 (7단계). Route: #/roles — 대표(OWNER) 전용.
// 레거시 usertype(SA·SC→대표, SB→상담실장, TT→강사) 기본값 위에 lms_staff_role 오버라이드를 부여·해제한다.
import { api, auth } from '../api.js';
import { esc } from '../dom.js';
import { createDataGrid, rowNumberCol } from '../grid.js';
import { confirmModal, openFormModal } from '../modal.js';
import { kst, myRole } from './levelTests.js';

const ROLE = { OWNER: { label: '대표', pill: 'pill-done' }, COUNSELOR: { label: '상담실장', pill: 'pill-contacted' }, TEACHER: { label: '강사', pill: 'pill-reserved' } };
const USERTYPE = { SA: '슈퍼관리자', SC: '관리자', SB: '운영자', TT: '강사' };
const pillOf = (s) => (s ? `<span class="pill ${ROLE[s]?.pill || 'pill-cancelled'}">${esc(ROLE[s]?.label || s)}</span>` : '<span class="pill pill-cancelled">역할 없음</span>');

export function renderRoles(view) {
  view.innerHTML = `
    <div class="page-head">
      <div><h1>LMS 역할 관리</h1><p>운영 계정(wiz_admin)의 LMS 역할입니다. 기본값은 레거시 분류에서 오고, 필요하면 오버라이드로 바꿉니다. 대표만 변경할 수 있습니다.</p></div>
      <div class="intake-kpis" aria-live="polite"></div>
    </div>
    <div class="card"><div id="grid"></div></div>`;
  const kpis = view.querySelector('.intake-kpis');
  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      rowNumberCol(() => 0),
      { headerName: '아이디', field: 'userid', minWidth: 140, cellClass: 'cell-link' },
      { headerName: '이름', field: 'username', minWidth: 120 },
      { headerName: '레거시 분류', field: 'usertype', minWidth: 130, valueFormatter: (p) => `${USERTYPE[p.value] || '-'} (${p.value || '-'})` },
      { headerName: 'LMS 역할', field: 'role', minWidth: 110, cellRenderer: (p) => pillOf(p.value) },
      { headerName: '오버라이드', field: 'overrideRole', minWidth: 110, valueFormatter: (p) => (p.value ? ROLE[p.value]?.label || p.value : '기본값') },
      { headerName: '부여', field: 'grantedAt', minWidth: 190, valueFormatter: (p) => (p.value ? `${kst(p.value)} · ${p.data.grantedBy || ''}` : '-') },
      { headerName: '담당 반', field: 'classCount', minWidth: 90, valueFormatter: (p) => (p.value ? `${p.value}개` : '-') },
    ],
    onRowClicked: (row) => edit(row),
    clientPaging: true,
  });
  let classes = [];
  async function load() {
    grid.loading();
    try {
      const role = await myRole();
      if (role !== 'OWNER') { grid.showMessage('역할 관리는 대표(OWNER) 권한입니다.'); kpis.innerHTML = '<span class="intake-kpi is-warn"><small>조회 권한 없음</small></span>'; return; }
      const [rows, cs] = await Promise.all([api.get('/api/roles'), api.get('/api/classes').catch(() => [])]);
      classes = cs;
      rows.forEach((r) => { r.classCount = cs.filter((c) => c.teacherUserid === r.userid && c.status === 'ACTIVE').length; });
      grid.setData(rows, { page: 1, totalPages: 1, totalItems: rows.length });
      const by = { OWNER: 0, COUNSELOR: 0, TEACHER: 0, none: 0 }; rows.forEach((r) => { by[r.role || 'none']++; });
      kpis.innerHTML = `<span class="intake-kpi"><small>대표</small><b>${by.OWNER}</b></span><span class="intake-kpi"><small>상담실장</small><b>${by.COUNSELOR}</b></span><span class="intake-kpi"><small>강사</small><b>${by.TEACHER}</b></span><span class="intake-kpi ${by.none ? 'is-warn' : ''}"><small>역할 없음</small><b>${by.none}</b></span><span class="intake-kpi"><small>오버라이드</small><b>${rows.filter((r) => r.overrideRole).length}</b></span>`;
    } catch (err) { grid.showMessage(err.message); }
  }
  async function edit(row) {
    const self = row.userid === auth.user?.userid;
    const v = await openFormModal({
      title: `${row.username || row.userid} 역할`,
      message: `레거시 분류 ${USERTYPE[row.usertype] || row.usertype || '-'} → 기본 역할 ${ROLE[row.role]?.label || '없음'}. 오버라이드를 두면 분류와 무관하게 이 역할로 동작합니다.${row.classCount ? ` 담당 반 ${row.classCount}개.` : ''}`,
      fields: [{ name: 'role', label: '역할', type: 'select', required: true, value: row.overrideRole || row.role || 'TEACHER', options: Object.entries(ROLE).map(([k, r]) => [k, r.label]) }],
      submitLabel: '오버라이드 저장',
    });
    if (!v) return;
    try {
      await api.put(`/api/roles/${encodeURIComponent(row.userid)}`, { role: v.role });
      if (row.overrideRole && !self && await confirmModal('기본값으로 되돌리기?', '방금 저장한 오버라이드를 유지하려면 취소를 누르세요. 확인을 누르면 오버라이드를 제거하고 레거시 분류 기본값으로 돌아갑니다.', { submitLabel: '오버라이드 제거' })) {
        await api.del(`/api/roles/${encodeURIComponent(row.userid)}`);
      }
      load();
    } catch (err) { await confirmModal('실패', err.message, { submitLabel: '확인' }); }
  }
  load();
  return () => grid.destroy();
}
