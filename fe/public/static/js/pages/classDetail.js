// 클래스(분반) 상세 + 편성 (replaces bunban/bunbanRead.jsp): class info, student/lecture assignment, notes.
import { api } from '../api.js';
import { esc } from '../dom.js';
import { confirmModal, openFormModal } from '../modal.js';

const DAYS = [['1', '월'], ['2', '화'], ['3', '수'], ['4', '목'], ['5', '금'], ['6', '토'], ['7', '일']];

export async function renderClassDetail(view, cuNo) {
  const data = await api.get('/api/screens/bunbanRead', { cu_no: cuNo });
  const b = data.objects.bInfo;
  if (!b) throw new Error('클래스 정보를 찾을 수 없습니다.');
  const L = data.lists;
  const days = String(b.cu_opt3 || '');

  const userRow = (u) => `<label class="dual__row"><input type="checkbox" value="${esc(u.id)}"> <b>${esc(u.name)}</b> <span class="hint">${esc(u.id)} · ${esc([u.addinfo3, u.addinfo4, u.addinfo5].filter(Boolean).join(' '))}</span></label>`;
  const lecRow = (l) => `<label class="dual__row"><input type="checkbox" value="${esc(l.leccode)}"> ${esc(l.lecname)} <span class="hint">${esc(l.leccode)}</span></label>`;
  const dual = (id, title, left, right, rowFn, addLabel, removeLabel) => `
    <div class="card"><h2>${esc(title)}</h2>
      <div class="dual" data-dual="${id}">
        <div class="dual__col"><div class="dual__head">미배정 (${left.length})<input class="input input-sm" placeholder="검색" data-filter></div><div class="dual__list" data-side="left">${left.map(rowFn).join('') || '<p class="hint">없음</p>'}</div></div>
        <div class="dual__mid"><button class="btn btn-primary" type="button" data-move="add">${esc(addLabel)} →</button><button class="btn btn-neutral" type="button" data-move="remove">← ${esc(removeLabel)}</button></div>
        <div class="dual__col"><div class="dual__head">배정됨 (${right.length})<input class="input input-sm" placeholder="검색" data-filter></div><div class="dual__list" data-side="right">${right.map(rowFn).join('') || '<p class="hint">없음</p>'}</div></div>
      </div>
    </div>`;

  view.innerHTML = `
    <div class="page-head">
      <div><h1>클래스(분반) 상세</h1><p>${esc(b.cu_memo)} · 반번호 ${esc(b.cu_number || '-')}</p></div>
      <div class="toolbar" style="margin:0"><a class="btn btn-neutral" href="#/s/bunbanList">목록</a><button class="btn btn-danger" type="button" data-delete>클래스 삭제</button></div>
    </div>
    <div class="fit-scroll">
      <form class="card form-grid" id="info" novalidate>
        <label for="c-memo">반 이름 <span class="req">*</span></label><input id="c-memo" class="input" name="cu_memo" value="${esc(b.cu_memo)}" required>
        <label for="c-explan">대상</label><input id="c-explan" class="input" name="cu_explan" value="${esc(b.cu_explan)}">
        <label for="c-day">기간 시작</label><input id="c-day" class="input" type="date" name="cu_use_day" value="${esc(b.cu_use_day)}">
        <label for="c-time">기간 종료</label><input id="c-time" class="input" type="date" name="cu_use_time" value="${esc(b.cu_use_time)}">
        <label for="c-opt1">강사</label><input id="c-opt1" class="input" name="cu_opt1" value="${esc(b.cu_opt1)}">
        <label for="c-opt5">비고</label><input id="c-opt5" class="input" name="cu_opt5" value="${esc(b.cu_opt5)}">
        <label>요일</label><div class="checks">${DAYS.map(([v, t]) => `<label class="check"><input type="checkbox" name="dayofweek" value="${v}" ${days.includes(v) ? 'checked' : ''}> ${t}</label>`).join('')}</div>
        <p class="form-error" role="alert"></p>
        <div class="form-actions"><button class="btn btn-primary" type="submit">정보 저장</button><span class="hint">저장 시 요일 일정이 기간에 맞춰 다시 생성됩니다.</span></div>
      </form>
      ${dual('users', '학생 편성', L.listuser2 || [], L.listuser1 || [], userRow, '배정', '해제')}
      ${dual('lecs', '강의 편성', L.listlec2 || [], L.listlec1 || [], lecRow, '배정', '해제')}
      <div class="card"><h2>클래스 메모</h2>
        <div class="stack" id="notes">${(L.bblist || []).map((n) => `<div class="note"><b>${esc(n.title)}</b><p>${esc(n.memo1)}</p><button class="btn btn-sm btn-neutral" type="button" data-note-del="${esc(n.sn)}">삭제</button></div>`).join('') || '<p class="hint">메모가 없습니다.</p>'}</div>
        <div class="form-actions"><button class="btn btn-neutral" type="button" data-note-add>메모 추가</button></div>
      </div>
    </div>`;

  const scroller = view.querySelector('.fit-scroll');
  const fit = () => {
    const content = scroller.closest('.content');
    const top = scroller.getBoundingClientRect().top + window.scrollY;
    scroller.style.maxHeight = `${Math.max(240, window.innerHeight - top - (parseFloat(getComputedStyle(content).paddingBottom) || 0))}px`;
  };
  fit();
  window.addEventListener('resize', fit);

  const reload = () => { window.dispatchEvent(new HashChangeEvent('hashchange')); };
  const post = async (url, entries) => {
    const fd = new FormData();
    entries.forEach(([k, v]) => fd.append(k, v ?? ''));
    await api.postLegacy(url, fd);
  };

  // info
  const form = view.querySelector('#info');
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const err = form.querySelector('.form-error');
    err.textContent = '';
    try {
      const fd = new FormData(form);
      fd.set('cu_no', b.cu_no);
      fd.set('cu_kind', b.cu_kind || '고등부');
      fd.set('cu_category', b.cu_category || '');
      await api.postLegacy('bunbanSave', fd);
      reload();
    } catch (ex) { err.textContent = ex.message; }
  });

  // dual lists: chk1[] -> updBunBan1(add students) / 2(remove) / 3(add lectures) / 4(remove)
  const URLS = { users: { add: 'updBunBan1', remove: 'updBunBan2' }, lecs: { add: 'updBunBan3', remove: 'updBunBan4' } };
  view.querySelectorAll('.dual').forEach((box) => {
    box.querySelectorAll('[data-filter]').forEach((input) => input.addEventListener('input', () => {
      const q = input.value.trim().toLowerCase();
      input.closest('.dual__col').querySelectorAll('.dual__row').forEach((r) => { r.style.display = !q || r.textContent.toLowerCase().includes(q) ? '' : 'none'; });
    }));
    box.querySelectorAll('[data-move]').forEach((btn) => btn.addEventListener('click', async () => {
      const move = btn.dataset.move;
      const side = move === 'add' ? 'left' : 'right';
      const ids = [...box.querySelectorAll(`[data-side="${side}"] input:checked`)].map((c) => c.value);
      if (!ids.length) { alert('항목을 선택하세요.'); return; }
      btn.disabled = true;
      try {
        await post(URLS[box.dataset.dual][move], [['cu_no', b.cu_no], ...ids.map((id) => ['chk1', id])]);
        reload();
      } catch (ex) {
        // the legacy "unassigned" query can list items that already exist in the assignment table -> duplicate key
        alert(ex.message.includes('(500)') ? '처리하지 못했습니다. 이미 배정된 항목이 포함되어 있을 수 있습니다. 화면을 새로고침한 뒤 다시 시도하세요.' : ex.message);
        btn.disabled = false;
      }
    }));
  });

  // notes
  view.querySelector('[data-note-add]').addEventListener('click', async () => {
    const v = await openFormModal({ title: '메모 추가', fields: [{ name: 'title', label: '제목', required: true }, { name: 'memo1', label: '내용', type: 'textarea', required: true }], submitLabel: '추가' });
    if (!v) return;
    try { await post('bbBbsSave', [['cu_no', b.cu_no], ['bbstype', b.cu_no] /* notes are keyed by bbstype = class no */, ['title', v.title], ['memo1', v.memo1]]); reload(); } catch (ex) { alert(ex.message); }
  });
  view.querySelectorAll('[data-note-del]').forEach((btn) => btn.addEventListener('click', async () => {
    if (!await confirmModal('메모 삭제', '메모를 삭제할까요?')) return;
    try { await post('bbBbsDel', [['cu_no', b.cu_no], ['sn', btn.dataset.noteDel]]); reload(); } catch (ex) { alert(ex.message); }
  }));
  view.querySelector('[data-delete]').addEventListener('click', async () => {
    if (!await confirmModal('클래스 삭제', '클래스를 삭제하시겠습니까? 편성 정보도 함께 삭제됩니다.')) return;
    try { await post('bunbanDelete', [['cu_no', b.cu_no]]); window.location.hash = '#/s/bunbanList'; } catch (ex) { alert(ex.message); }
  });

  return () => window.removeEventListener('resize', fit);
}
