// Related legacy content lists share one workspace; existing save APIs power the editors.
import { esc } from '../dom.js';
import { FORMS } from '../forms.js';
import { renderCourses } from './courses.js';
import { renderExamResults } from './examResults.js';
import { renderHwpTool } from './hwpTool.js';
import { renderLegacyForm } from './legacyform.js';
import { renderScreen } from './screen.js';

const AREAS = {
  courses: {
    title: '강좌·강의', description: '강좌를 등록하고 연결된 강의·과제와 제출된 첨삭 과제를 한 화면에서 관리합니다.',
    tabs: [['courses', '강좌'], ['chapters', '강의·과제'], ['work', '첨삭·제출']],
  },
  exams: {
    title: '시험·문항', description: '시험지, 구성 문항, 서술형 문항과 응시결과를 이어서 확인합니다.',
    tabs: [['surveys', '시험지'], ['pool', '시험지 문항'], ['questions', '서술형 문항'], ['results', '응시결과']],
    action: '문항 엑셀 업로드',
  },
  resources: {
    title: '교재·자료', description: '교재 정보와 문항 파일 기반 문서 생성을 관리합니다.',
    tabs: [['books', '교재']], action: 'PDF·HWP 문서 생성',
  },
};

function editorModal(title, owner) {
  const wrap = document.createElement('div');
  wrap.className = 'content-editor-modal';
  wrap.innerHTML = `<div class="content-editor-modal__backdrop" data-close></div>
    <section class="content-editor-modal__panel" role="dialog" aria-modal="true" aria-label="${esc(title)}">
      <header class="content-editor-modal__head"><strong>${esc(title)}</strong><button type="button" class="record-modal__close" data-close aria-label="닫기">×</button></header>
      <div class="content-editor-modal__body"></div>
    </section>`;
  owner.append(wrap);
  let cleanup = null;
  const onKey = (event) => { if (event.key === 'Escape') close(); };
  const close = () => {
    if (!wrap.isConnected) return;
    document.removeEventListener('keydown', onKey);
    cleanup?.();
    cleanup = null;
    wrap.remove();
  };
  wrap.addEventListener('click', (event) => { if (event.target.closest('[data-close]')) close(); });
  document.addEventListener('keydown', onKey);
  wrap.querySelector('[aria-label="닫기"]').focus();
  return {
    body: wrap.querySelector('.content-editor-modal__body'), close,
    setCleanup(fn) { cleanup?.(); cleanup = null; if (wrap.isConnected) cleanup = fn; else fn?.(); },
  };
}

export function renderContentWorkspace(view, area, query = {}) {
  const cfg = AREAS[area];
  const active = cfg.tabs.find(([key]) => key === query.tab)?.[0] || cfg.tabs[0][0];
  const hashFor = (tab, params = {}) => `#/content/${area}?${new URLSearchParams({ tab, ...params })}`;
  let listCleanup = null;
  let currentModal = null;

  view.innerHTML = `<div class="page-head">
      <div><h1>${esc(cfg.title)}</h1><p>${esc(cfg.description)}</p></div>
      ${cfg.action ? `<button type="button" class="btn btn-primary" data-tool>${esc(cfg.action)}</button>` : ''}
    </div>
    ${cfg.tabs.length > 1 ? `<nav class="content-workspace__tabs" aria-label="${esc(cfg.title)} 작업">
      ${cfg.tabs.map(([key, label]) => `<a href="${hashFor(key)}" ${key === active ? 'aria-current="page"' : ''}>${esc(label)}</a>`).join('')}
    </nav>` : ''}
    <div class="content-workspace__body"></div>`;
  const host = view.querySelector('.content-workspace__body');

  function closeModal() { currentModal?.close(); currentModal = null; }
  function refreshList() {
    listCleanup?.();
    listCleanup = null;
    if (active === 'courses') listCleanup = renderCourses(host, { directOpen: true, onNavigate });
    else {
      const screen = { chapters: 'chapterList', work: 'worklist', surveys: 'surveyList', pool: 'surveypoolList',
        questions: 'khqslist', results: 'selectVwResponse', books: 'productList' }[active];
      listCleanup = renderScreen(screen, {
        directOpen: true, onNavigate,
        initialFilters: active === 'chapters' && query.code2 ? { code2: query.code2 }
          : active === 'pool' && query.svyno ? { svyno: query.svyno } : {},
      })(host);
    }
  }

  async function openForm(cfgForm, id, formQuery = {}) {
    closeModal();
    const modal = editorModal(`${cfgForm.title} ${id === 'new' ? '등록' : '수정'}`, view);
    currentModal = modal;
    const renderer = renderLegacyForm(cfgForm, {
      modal: true,
      onClose: closeModal,
      onDone: () => { closeModal(); if (cfgForm === FORMS.excelQuestions) window.location.hash = hashFor('questions'); else refreshList(); },
      onRoute: (route) => { closeModal(); window.location.hash = `#${route}`; },
    });
    try { modal.setCleanup(await renderer(modal.body, id, formQuery)); }
    catch (error) { if (modal.body.isConnected) modal.body.innerHTML = `<div class="card error-box">${esc(error.message || '양식을 불러오지 못했습니다.')}</div>`; }
  }

  function openResults(resultQuery) {
    closeModal();
    const modal = editorModal('응시결과 · 영역별 분석', view);
    currentModal = modal;
    let serial = 0;
    const show = async (userid = '') => {
      const current = ++serial;
      modal.body.innerHTML = '<div class="card">응시결과를 불러오는 중입니다.</div>';
      try {
        const cleanup = await renderExamResults(modal.body, null, { ...resultQuery, uuid: userid },
          { modal: true, onBack: closeModal, onSelect: show });
        if (current === serial) modal.setCleanup(cleanup);
        else cleanup?.();
      } catch (error) {
        if (current === serial && modal.body.isConnected) modal.body.innerHTML = `<div class="card error-box">${esc(error.message || '응시결과를 불러오지 못했습니다.')}</div>`;
      }
    };
    show(resultQuery.uuid || '');
  }

  function onNavigate(route) {
    const url = new URL(route, window.location.origin);
    const path = decodeURIComponent(url.pathname);
    const params = Object.fromEntries(url.searchParams);
    const match = path.match(/^\/(courses|chapters|surveys|questions|products)\/(new|\d+)$/);
    if (match) {
      const form = { courses: FORMS.courses, chapters: FORMS.chapters, surveys: FORMS.surveys,
        questions: FORMS.questions, products: FORMS.products }[match[1]];
      if (params.code2) query.code2 = params.code2;
      openForm(form, match[2], params);
      return true;
    }
    if (path === '/exam-results') { openResults(params); return true; }
    return false;
  }

  view.querySelector('[data-tool]')?.addEventListener('click', () => {
    if (area === 'exams') openForm(FORMS.excelQuestions, 'new');
    else {
      closeModal();
      currentModal = editorModal('PDF·HWP 문서 생성', view);
      renderHwpTool(currentModal.body);
    }
  });
  refreshList();
  return () => { closeModal(); listCleanup?.(); };
}
