// 권한 관리 (replaces member1/MemberPermi.jsp): which legacy screens each admin role may open (tuserpermi).
import { api } from '../api.js';
import { esc } from '../dom.js';
import { createDataGrid } from '../grid.js';
import { openFormModal } from '../modal.js';

export async function renderPermissions(view, _id, query = {}) {
  const { roles } = await api.get('/api/staff/options');
  let usertype = query.usertype || roles[0]?.value || 'SA';

  view.innerHTML = `
    <div class="page-head">
      <div><h1>권한 관리</h1><p>역할별로 사용할 수 있는 화면(프로그램)을 설정합니다. 목록 API도 같은 설정으로 403을 판단합니다.</p></div>
      <div class="toolbar" style="margin:0">
        <label for="p-role">역할</label>
        <select id="p-role" class="select">${roles.map((r) => `<option value="${esc(r.value)}" ${r.value === usertype ? 'selected' : ''}>${esc(r.label)} (${esc(r.value)})</option>`).join('')}</select>
        <button class="btn btn-primary" type="button" data-add>프로그램 등록</button>
      </div>
    </div>
    <div class="card"><div id="grid"></div></div>`;

  const grid = createDataGrid(view.querySelector('#grid'), {
    columnDefs: [
      { headerName: '프로그램명', field: 'progname', flex: 2, minWidth: 220 },
      { headerName: '설명', field: 'progmemo', flex: 2, minWidth: 200 },
      {
        headerName: '사용여부', width: 120, sortable: true, valueGetter: (p) => (Number(p.data?.sn) > 0 ? 1 : 0),
        cellRenderer: (p) => {
          if (!p.data) return '';
          const on = Number(p.data.sn) > 0;
          const pill = document.createElement('span');
          pill.className = `pill ${on ? 'pill-on' : 'pill-off'}`;
          pill.textContent = on ? '사용' : '미사용';
          return pill;
        },
      },
      {
        headerName: '관리', width: 120, sortable: false,
        cellRenderer: (p) => {
          if (!p.data) return '';
          const on = Number(p.data.sn) > 0;
          const b = document.createElement('button');
          b.type = 'button';
          b.className = `btn btn-sm ${on ? 'btn-neutral' : 'btn-primary'}`;
          b.textContent = on ? '해제' : '허용';
          b.addEventListener('click', async (e) => {
            e.stopPropagation();
            b.disabled = true;
            try {
              if (on) await api.getLegacy(`MemberPermiDel?sn=${encodeURIComponent(p.data.sn)}&srchusertype=${encodeURIComponent(usertype)}`);
              else {
                const fd = new FormData();
                fd.set('usertype', usertype);
                fd.set('progname', p.data.progname);
                await api.postLegacy('MemberPermiSave', fd);
              }
              await load();
            } catch (err) {
              alert(err.message);
              b.disabled = false;
            }
          });
          return b;
        },
      },
    ],
  });

  async function load() {
    grid.loading();
    try {
      const data = await api.get('/api/screens/MemberPermi', { srchusertype: usertype, displayRowCount: 100 });
      grid.setData(data.lists.listview || []);
    } catch (err) {
      grid.showMessage(err.message);
    }
  }

  view.querySelector('#p-role').addEventListener('change', (e) => { usertype = e.target.value; load(); });
  view.querySelector('[data-add]').addEventListener('click', async () => {
    const values = await openFormModal({
      title: '프로그램(화면) 권한 등록',
      fields: [
        { name: 'progname', label: '프로그램명', required: true, placeholder: '예: usert/studentList' },
        { name: 'usertype', label: '역할', type: 'select', value: usertype, options: roles.map((r) => [r.value, `${r.label} (${r.value})`]) },
      ],
      submitLabel: '등록',
    });
    if (!values) return;
    try {
      const fd = new FormData();
      Object.entries(values).forEach(([k, v]) => fd.set(k, v));
      await api.postLegacy('MemberPermiSave', fd);
      usertype = values.usertype;
      view.querySelector('#p-role').value = usertype;
      await load();
    } catch (err) {
      alert(err.message);
    }
  });

  load();
  return () => grid.destroy();
}
