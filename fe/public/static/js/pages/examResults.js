// 응시결과 상세 (replaces survey2/ressvyList.jsp): takers of one exam, a taker's score card and radar chart.
// Route: #/exam-results?testcode=..&idx=..&testicon=..[&uuid=<userid>]
import { api } from '../api.js';
import { radarChart } from '../charts.js';
import { esc, fmt } from '../dom.js';
import { createDataGrid } from '../grid.js';
import { confirmModal } from '../modal.js';

export async function renderExamResults(view, _id, query = {}, options = {}) {
  const params = { testcode: query.testcode || '', idx: query.idx || '', testicon: query.testicon || '', uuid: query.uuid || '0' };
  const data = await api.get('/api/screens/selectVwResponseOne', params);
  const takers = data.lists.hhlist || [];
  const radar = data.lists.radarList || [];
  const s = data.objects.splist || null;
  const selected = query.uuid || '';
  const examName = s?.testname || takers[0]?.testcode || params.testcode;

  view.innerHTML = `
    <div class="page-head">
      <div><h1>응시결과 관리</h1><p>${esc(examName)} · 응시자 ${fmt.number(takers.length)}명 · 응시자를 선택하면 점수와 영역별 분석이 표시됩니다.</p></div>
      ${options.modal ? '<button class="btn btn-neutral" type="button" data-back>닫기</button>' : '<a class="btn btn-neutral" href="#/s/selectVwResponse">목록</a>'}
    </div>
    <div class="split fit-scroll">
      <div class="card"><h2>응시자</h2><div id="takers"></div></div>
      <div class="stack">
        <div class="card" id="score">
          ${s ? `<h2>${esc(s.username || '')} <span class="hint">(${esc(s.memid || '')})</span></h2>
            <div class="stats stats--compact">
              <div class="stat"><div class="k">점수</div><div class="v">${esc(fmt.number(s.totalpoint))}<small>점</small></div></div>
              <div class="stat"><div class="k">순위</div><div class="v">${esc(fmt.number(s.ranking))}<small>/ ${esc(fmt.number(s.tcnt))}</small></div></div>
              <div class="stat"><div class="k">최고점</div><div class="v">${esc(fmt.number(s.mxpoint))}</div></div>
              <div class="stat"><div class="k">평균</div><div class="v">${esc(fmt.number(s.avpoint))}</div></div>
            </div>
            <p class="hint">응시일 ${esc(fmt.datetime(s.wdate))}${data.objects.uuid ? ` · <a href="/q?u=${esc(data.objects.uuid)}" target="_blank" rel="noopener">학생용 리포트 열기</a>` : ''}</p>`
            : '<p class="hint">왼쪽 목록에서 응시자를 선택하세요.</p>'}
        </div>
        <div class="card"><h2>문항 속성별 정답률</h2><p class="hint">제출 답안을 영역별로 묶고, 영역이 적으면 유형·난도·주제로 보완합니다. 한 문항은 여러 속성 축에 포함될 수 있습니다.</p><div id="radar" class="chart-surface ${radar.length ? '' : 'empty'}">${radar.length ? '' : '선택된 응시자가 없거나 분석 데이터가 없습니다.'}</div>
          ${radar.length ? `<div class="radar-detail">${radar.map((r) => `<span><b>${esc(r.codename)}</b> ${esc(fmt.number(r.sjpoint))}% <small>· 시험 평균 ${esc(fmt.number(r.averagePoint))}% · ${esc(fmt.number(r.questionCount))}문항</small></span>`).join('')}</div>` : ''}
        </div>
      </div>
    </div>`;

  // keep everything inside the viewport: the split box scrolls, never the page
  view.querySelector('[data-back]')?.addEventListener('click', () => options.onBack?.());
  const selectTaker = (userid = '') => {
    if (options.onSelect) options.onSelect(userid);
    else window.location.hash = `#/exam-results?testcode=${encodeURIComponent(params.testcode)}&idx=${encodeURIComponent(params.idx)}&testicon=${encodeURIComponent(params.testicon)}${userid ? `&uuid=${encodeURIComponent(userid)}` : ''}`;
  };
  const scroller = options.modal ? null : view.querySelector('.fit-scroll');
  const fit = () => {
    if (!scroller) return;
    const content = scroller.closest('.content');
    const top = scroller.getBoundingClientRect().top + window.scrollY;
    scroller.style.maxHeight = `${Math.max(240, window.innerHeight - top - (parseFloat(getComputedStyle(content).paddingBottom) || 0))}px`;
  };
  if (scroller) { fit(); window.addEventListener('resize', fit); }

  const grid = createDataGrid(view.querySelector('#takers'), {
    columnDefs: [
      { headerName: '이름', field: 'username', minWidth: 110 },
      { headerName: '아이디', field: 'userid', minWidth: 150, cellClass: 'cell-link' },
      { headerName: '응시일', field: 'wdate', minWidth: 150, valueFormatter: (p) => fmt.datetime(p.value) },
      {
        headerName: '관리', width: 110, sortable: false,
        cellRenderer: (p) => {
          if (!p.data) return '';
          const b = document.createElement('button');
          b.type = 'button';
          b.className = 'btn btn-sm btn-danger';
          b.textContent = '초기화';
          b.title = '이 응시자의 답안을 삭제해 다시 응시할 수 있게 합니다';
          b.addEventListener('click', async (e) => {
            e.stopPropagation();
            if (!(await confirmModal('시험 초기화', `${p.data.username} (${p.data.userid}) 의 응시 기록을 삭제합니다. 계속할까요?`))) return;
            try {
              const fd = new FormData();
              fd.set('examno', params.testcode);
              fd.set('usersessionid', p.data.userid);
              await api.postLegacy('deledmsaveexamuser', fd);
              selectTaker('');
              if (!options.modal) window.dispatchEvent(new HashChangeEvent('hashchange'));
            } catch (err) {
              alert(err.message);
            }
          });
          return b;
        },
      },
    ],
    onRowClicked: (row) => selectTaker(row.userid),
    gridOptions: { getRowClass: (p) => (p.data?.userid === selected ? 'row-selected' : '') },
  });
  grid.setData(takers);

  let chart = null;
  if (radar.length) chart = radarChart(view.querySelector('#radar'), radar.map((r) => r.codename), radar.map((r) => Number(r.sjpoint) || 0), { unit: '%', max: 100, comparisonValues: radar.map((r) => Number(r.averagePoint) || 0) });
  return () => { if (scroller) window.removeEventListener('resize', fit); grid.destroy(); chart?.destroy?.(); };
}
