// Hash router + auth guard.
import { api, auth } from './api.js';
import { mountShell, unmountShell } from './layout.js';
import { renderLogin } from './pages/login.js';
import { renderDashboard } from './pages/dashboard.js';
import { renderStudents } from './pages/students.js';
import { renderCourses } from './pages/courses.js';
import { renderMonthlyStats, renderCourseStats, renderExamStats } from './pages/stats.js';
import { renderScreen } from './pages/screen.js';
import { SCREENS } from './screens.js';
import { renderGuardianForm } from './pages/guardian.js';
import { renderStaffForm } from './pages/staff.js';
import { renderLegacyForm } from './pages/legacyform.js';
import { FORMS } from './forms.js';

// Detail/form screens migrated from JSP: pattern -> { title, menu route to highlight, render(view, id) }
const FORM_ROUTES = [
  { pattern: /^\/guardians\/(new|\d+)$/, title: '보호자', menu: '/s/etcgoList', render: renderGuardianForm },
  { pattern: /^\/staff\/(new|[^/]+)$/, title: '관리자', menu: '/s/staffList', render: renderStaffForm },
  { pattern: /^\/codes\/(new|\d+)$/, title: '코드', menu: '/s/usercodeList', render: renderLegacyForm(FORMS.codes) },
  { pattern: /^\/banners\/(new|\d+)$/, title: '홈피 배너', menu: '/s/slbannerList', render: renderLegacyForm(FORMS.banners) },
  { pattern: /^\/chapters\/(new|\d+)$/, title: '강의/과제', menu: '/s/chapterList', render: renderLegacyForm(FORMS.chapters) },
  { pattern: /^\/products\/(new|\d+)$/, title: '교재', menu: '/s/productList', render: renderLegacyForm(FORMS.products) },
  { pattern: /^\/courses\/(new|\d+)$/, title: '강좌', menu: '/courses', render: renderLegacyForm(FORMS.courses) },
  { pattern: /^\/surveys\/(new|\d+)$/, title: '시험지', menu: '/s/surveyList', render: renderLegacyForm(FORMS.surveys) },
  { pattern: /^\/classes\/(new)$/, title: '클래스(분반)', menu: '/s/bunbanList', render: renderLegacyForm(FORMS.classes) },
  { pattern: /^\/orders\/(\d+)$/, title: '교재 주문', menu: '/s/basketList', render: renderLegacyForm(FORMS.orders) },
  { pattern: /^\/students\/([^/]+)$/, title: '수강생', menu: '/students', render: renderLegacyForm(FORMS.students) },
];

const ROUTES = {
  '/dashboard': { title: '대시보드', render: renderDashboard },
  '/students': { title: '수강생 관리', render: renderStudents },
  '/courses': { title: '강좌정보관리', render: renderCourses },
  '/stats/monthly': { title: '월별 추이', render: renderMonthlyStats },
  '/stats/courses': { title: '강좌별 수강인원', render: renderCourseStats },
  '/stats/exams': { title: '시험별 응시인원', render: renderExamStats },
  // Remaining list screens, served by the generic adapter page
  ...Object.fromEntries(Object.entries(SCREENS).map(([key, cfg]) => [`/s/${key}`, { title: cfg.title, render: renderScreen(key) }])),
};

const root = document.getElementById('app');
let cleanup = null;

async function navigate() {
  const [rawPath, rawQuery] = (window.location.hash.replace(/^#/, '') || '/dashboard').split('?');
  const path = decodeURIComponent(rawPath);
  const query = Object.fromEntries(new URLSearchParams(rawQuery || ''));

  if (typeof cleanup === 'function') cleanup();
  cleanup = null;

  if (path === '/logout') {
    await api.logout();
    window.location.replace('#/login');
    return;
  }

  if (path === '/login') {
    if (auth.isValid()) { window.location.replace('#/dashboard'); return; }
    unmountShell();
    document.title = '로그인 · AI LMS';
    cleanup = renderLogin(root);
    return;
  }

  if (!auth.isValid()) {
    auth.clear();
    window.location.replace('#/login');
    return;
  }

  const form = FORM_ROUTES.map((r) => ({ r, m: path.match(r.pattern) })).find((x) => x.m);
  const route = ROUTES[path] || (form && { title: form.r.title, render: (v) => form.r.render(v, form.m[1], query) });
  if (!route) { window.location.replace('#/dashboard'); return; }

  const view = mountShell(root, form ? form.r.menu : path);
  document.title = `${route.title} · AI LMS`;
  view.scrollTop = 0;
  try {
    cleanup = await route.render(view);
  } catch (err) {
    view.innerHTML = `<div class="card error-box"></div>`;
    view.firstElementChild.textContent = err.message || '화면을 불러오지 못했습니다.';
  }
}

window.addEventListener('hashchange', navigate);
navigate();
