// 일정 관리 (replaces posts/calendar.jsp + vwcal/newcal popups) with FullCalendar (vendored).
import { api, auth } from '../api.js';
import { esc } from '../dom.js';
import { confirmModal, openFormModal } from '../modal.js';

const pad = (n) => String(n).padStart(2, '0');
const HOURS = Array.from({ length: 11 }, (_, i) => [String(10 + i), `${10 + i}시`]);
const MINUTES = ['00', '10', '20', '30', '40', '50'].map((m) => [m, `${m}분`]);

export async function renderCalendar(view) {
  view.innerHTML = `
    <div class="page-head">
      <div><h1>일정 관리</h1><p>날짜를 클릭하면 일정을 등록하고, 일정을 클릭하면 수정·삭제합니다.</p></div>
      <button class="btn btn-primary" type="button" data-new>일정 등록</button>
    </div>
    <div class="card" id="cal-card"><div id="calendar"></div></div>`;

  const FC = window.FullCalendar;
  const el = view.querySelector('#calendar');
  if (!FC) { el.innerHTML = '<div class="error-box">달력 라이브러리를 불러오지 못했습니다.</div>'; return () => {}; }

  // Legacy rows carry a day offset from today (ddd) and the time (hh:mi); rebuild real dates.
  async function loadEvents() {
    const data = await api.get('/api/screens/calendar');
    const today = new Date();
    return (data.lists.listview || []).map((r) => {
      const d = new Date(today.getFullYear(), today.getMonth(), today.getDate() + (Number(r.ddd) || 0), Number(r.hh) || 0, Number(r.mi) || 0);
      return { id: String(r.sn), title: r.title || r.cuhp || '(제목 없음)', start: d, color: Number(r.prgcode) > 999 ? '#2A8156' : '#cc7468', extendedProps: { sn: r.sn } };
    });
  }

  async function editEvent(sn) {
    const data = await api.get('/api/screens/vwcal', { sn });
    const m = data.objects.mvo || {};
    const values = await openFormModal({
      title: '일정 수정',
      fields: [
        { name: 'ymd', label: '날짜', type: 'date', value: (m.ymd || '').replace(/^(\d{4})(\d{2})(\d{2})$/, '$1-$2-$3'), required: true },
        { name: 'hh', label: '시', type: 'select', options: HOURS, value: m.hh },
        { name: 'mi', label: '분', type: 'select', options: MINUTES, value: m.mi },
        { name: 'cuhp', label: '대상/연락처', value: m.cuhp, required: true },
        { name: 'prgcode', label: '구분 코드', value: m.prgcode, placeholder: '999 초과: 초록, 이하: 빨강' },
        { name: 'cumemo', label: '메모', type: 'textarea', value: m.cumemo },
      ],
    });
    if (!values) return;
    await save({ ...m, ...values, sn: m.sn ?? sn });
  }

  async function newEvent(dateStr) {
    const values = await openFormModal({
      title: '일정 등록',
      fields: [
        { name: 'ymd', label: '날짜', type: 'date', value: dateStr || '', required: true },
        { name: 'hh', label: '시', type: 'select', options: HOURS, value: '10' },
        { name: 'mi', label: '분', type: 'select', options: MINUTES, value: '00' },
        { name: 'cuhp', label: '대상/연락처', required: true },
        { name: 'prgcode', label: '구분 코드', placeholder: '999 초과: 초록, 이하: 빨강' },
        { name: 'cumemo', label: '메모', type: 'textarea' },
      ],
      submitLabel: '등록',
    });
    if (!values) return;
    await save(values);
  }

  /** calSave fields mirror the legacy popup form (customerid/userid/cuemail/status were fixed hidden values there). */
  async function save(v) {
    const [yyyy, mm, dd] = String(v.ymd || '').split('-');
    const fd = new FormData();
    const fields = { sn: v.sn ?? '', yyyy, mm, dd, ymd: `${yyyy}${mm}${dd}`, hh: v.hh, mi: v.mi, cuhp: v.cuhp, cumemo: v.cumemo ?? '', prgcode: v.prgcode ?? '',
      customerid: v.customerid || '1', userid: v.userid || '1', cuemail: v.cuemail || 'a@a.com', status: v.status || '1', adminuid: auth.user?.userid || '' };
    Object.entries(fields).forEach(([k, val]) => fd.set(k, val ?? ''));
    await api.postLegacy('calSave', fd);
    calendar.refetchEvents();
  }

  const calendar = new FC.Calendar(el, {
    initialView: 'dayGridMonth',
    locale: 'ko',
    height: 'auto',
    headerToolbar: { left: 'prev,next today', center: 'title', right: 'dayGridMonth,timeGridWeek,listMonth' },
    buttonText: { today: '오늘', month: '월', week: '주', list: '목록' },
    dayMaxEvents: true,
    events: (_info, success, failure) => loadEvents().then(success).catch(failure),
    dateClick: (info) => newEvent(info.dateStr),
    eventClick: async (info) => {
      info.jsEvent.preventDefault();
      const sn = info.event.extendedProps.sn;
      const action = await openFormModal({ title: info.event.title, message: info.event.start.toLocaleString('ko-KR'), fields: [], submitLabel: '수정' });
      if (action === null) return;
      await editEvent(sn);
    },
    eventDidMount: (info) => {
      // right-click (or long press) deletes
      info.el.addEventListener('contextmenu', async (e) => {
        e.preventDefault();
        if (!await confirmModal('일정 삭제', `'${info.event.title}' 일정을 삭제할까요?`)) return;
        const fd = new FormData();
        fd.set('sn', info.event.extendedProps.sn);
        try { await api.postLegacy('calDel', fd); calendar.refetchEvents(); } catch (err) { alert(err.message); }
      });
    },
  });
  calendar.render();

  // fit the calendar to the viewport (no page scroll)
  function fit() {
    const card = view.querySelector('#cal-card');
    const top = card.getBoundingClientRect().top + window.scrollY;
    const content = card.closest('.content');
    const h = window.innerHeight - top - (parseFloat(getComputedStyle(content).paddingBottom) || 0) - 40;
    calendar.setOption('height', Math.max(420, h));
    // the toolbar/title sit outside the computed grid; take any residual page overflow off the calendar
    const over = document.documentElement.scrollHeight - window.innerHeight;
    if (over > 0) calendar.setOption('height', Math.max(360, h - over));
  }
  fit();
  window.addEventListener('resize', fit);
  view.querySelector('[data-new]').addEventListener('click', () => newEvent(''));

  return () => { window.removeEventListener('resize', fit); calendar.destroy(); };
}

export { esc };
