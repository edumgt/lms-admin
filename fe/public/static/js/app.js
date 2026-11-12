// Hash router + auth guard.
import { api, auth } from './api.js';
import { mountShell, unmountShell } from './layout.js';
import { renderLogin } from './pages/login.js';
import { renderDashboard } from './pages/dashboard.js';
import { renderStudents } from './pages/students.js';
import { renderCourses } from './pages/courses.js';
import { renderContentWorkspace } from './pages/contentWorkspace.js';
import { renderMonthlyStats, renderCourseStats, renderExamStats } from './pages/stats.js';
import { renderScreen } from './pages/screen.js';
import { SCREENS } from './screens.js';
import { renderGuardianForm } from './pages/guardian.js';
import { renderStaffForm } from './pages/staff.js';
import { renderLegacyForm } from './pages/legacyform.js';
import { FORMS } from './forms.js';
import { renderPermissions } from './pages/permissions.js';
import { renderExamResults } from './pages/examResults.js';
import { renderCalendar } from './pages/calendar.js';
import { renderClassDetail } from './pages/classDetail.js';
import { renderHwpTool } from './pages/hwpTool.js';
import { renderIntakes } from './pages/intakes.js';
import { renderLevelTests } from './pages/levelTests.js';
import { renderDiagnoses } from './pages/diagnoses.js';
import { renderLmsStudents } from './pages/lmsStudents.js';
import { renderClasses, renderAttendance } from './pages/classes.js';
import { renderHomework, renderHomeworkReview } from './pages/homework.js';
import { renderReports } from './pages/reports.js';
import { renderRules } from './pages/rules.js';
import { renderAiJobs } from './pages/aiJobs.js';
import { renderRoles } from './pages/roles.js';

// Detail/form screens migrated from JSP: pattern -> { title, menu route to highlight, render(view, id) }
const FORM_ROUTES = [
  { pattern: /^\/guardians\/(new|\d+)$/, title: '보호자', menu: '/s/etcgoList', render: renderGuardianForm },
  { pattern: /^\/staff\/(new|[^/]+)$/, title: '관리자', menu: '/s/staffList', render: renderStaffForm },
  { pattern: /^\/codes\/(new|\d+)$/, title: '코드', menu: '/s/usercodeList', render: renderLegacyForm(FORMS.codes) },
  { pattern: /^\/banners\/(new|\d+)$/, title: '홈피 배너', menu: '/s/slbannerList', render: renderLegacyForm(FORMS.banners) },
  { pattern: /^\/chapters\/(new|\d+)$/, title: '강의/과제', menu: '/content/courses', render: renderLegacyForm(FORMS.chapters) },
  { pattern: /^\/products\/(new|\d+)$/, title: '교재', menu: '/content/resources', render: renderLegacyForm(FORMS.products) },
  { pattern: /^\/courses\/(new|\d+)$/, title: '강좌', menu: '/content/courses', render: renderLegacyForm(FORMS.courses) },
  { pattern: /^\/surveys\/(new|\d+)$/, title: '시험지', menu: '/content/exams', render: renderLegacyForm(FORMS.surveys) },
  { pattern: /^\/classes\/(new)$/, title: '클래스(분반)', menu: '/s/bunbanList', render: renderLegacyForm(FORMS.classes) },
  // Order identifiers are external order numbers (for example
  // DEMOBOOK20261001), not numeric database IDs.
  { pattern: /^\/orders\/([^/]+)$/, title: '교재 주문', menu: '/s/basketList', render: renderLegacyForm(FORMS.orders) },
  { pattern: /^\/students\/([^/]+)$/, title: '수강생', menu: '/students', render: renderLegacyForm(FORMS.students) },
  { pattern: /^\/classes\/(\d+)$/, title: '클래스(분반)', menu: '/s/bunbanList', render: renderClassDetail },
  { pattern: /^\/posts\/(new|\d+)$/, title: '게시물', menu: '/s/bbsList', render: renderLegacyForm(FORMS.posts) },
  { pattern: /^\/questions\/(new|\d+)$/, title: '서술형 문항', menu: '/content/exams', render: renderLegacyForm(FORMS.questions) },
  { pattern: /^\/qstn\/(\d+)$/, title: '시험지 문항', menu: '/content/exams', render: renderLegacyForm(FORMS.qstn) },
  { pattern: /^\/enroll\/(course|exam|book)$/, title: '신청 대행', menu: '/s/CosUserList', render: (v, kind, q) => renderLegacyForm(FORMS['enroll_' + kind])(v, 'new', q) },
  { pattern: /^\/exam-results$/, title: '응시결과 관리', menu: '/content/exams', render: renderExamResults },
  { pattern: /^\/permissions$/, title: '권한 관리', menu: '/permissions', render: renderPermissions },
  { pattern: /^\/calendar$/, title: '일정 관리', menu: '/calendar', render: renderCalendar },
  { pattern: /^\/tools\/excel-students$/, title: '재원생 엑셀업로드', menu: '/tools/excel-students', render: (v, _i, q) => renderLegacyForm(FORMS.excelStudents)(v, 'new', q) },
  { pattern: /^\/tools\/excel-questions$/, title: '문항 엑셀업로드', menu: '/content/exams', render: (v, _i, q) => renderLegacyForm(FORMS.excelQuestions)(v, 'new', q) },
  { pattern: /^\/tools\/hwp$/, title: 'PDF, HWP 관리', menu: '/content/resources', render: renderHwpTool },
  { pattern: /^\/level-tests$/, title: '레벨테스트 응시', menu: '/level-tests', render: (v, _i, q) => renderLevelTests(v, q) },
  { pattern: /^\/diagnoses$/, title: '진단서 · 반 배정', menu: '/diagnoses', render: (v, _i, q) => renderDiagnoses(v, q) },
  { pattern: /^\/lms-students$/, title: '학생 관리 (LMS)', menu: '/lms-students', render: (v, _i, q) => renderLmsStudents(v, q) },
  { pattern: /^\/classes$/, title: '반 운영', menu: '/classes', render: (v, _i, q) => renderClasses(v, q) },
  { pattern: /^\/attendance$/, title: '출석부', menu: '/attendance', render: (v, _i, q) => renderAttendance(v, q) },
  { pattern: /^\/homework$/, title: '숙제 · 오답 피드백', menu: '/homework', render: (v, _i, q) => renderHomework(v, q) },
  { pattern: /^\/homework-review$/, title: '숙제 제출 검토', menu: '/homework-review', render: (v, _i, q) => renderHomeworkReview(v, q) },
  { pattern: /^\/reports$/, title: '학부모 리포트', menu: '/reports', render: (v, _i, q) => renderReports(v, q) },
  { pattern: /^\/rules$/, title: '룰 · 프롬프트', menu: '/rules', render: (v) => renderRules(v) },
  { pattern: /^\/ai-jobs$/, title: 'AI 작업 큐', menu: '/ai-jobs', render: (v) => renderAiJobs(v) },
  { pattern: /^\/roles$/, title: 'LMS 역할 관리', menu: '/roles', render: (v) => renderRoles(v) },
];

const ROUTES = {
  '/dashboard': { title: '대시보드', render: renderDashboard },
  '/intakes': { title: '접수 관리', render: renderIntakes },
  '/students': { title: '수강생 관리', render: renderStudents },
  '/courses': { title: '강좌정보관리', render: renderCourses },
  '/content/courses': { title: '강좌·강의', render: (v, q) => renderContentWorkspace(v, 'courses', q) },
  '/content/exams': { title: '시험·문항', render: (v, q) => renderContentWorkspace(v, 'exams', q) },
  '/content/resources': { title: '교재·자료', render: (v, q) => renderContentWorkspace(v, 'resources', q) },
  '/stats/monthly': { title: '월별 추이', render: renderMonthlyStats },
  '/stats/courses': { title: '강좌별 수강인원', render: renderCourseStats },
  '/stats/exams': { title: '시험별 응시인원', render: renderExamStats },
  // Remaining list screens, served by the generic adapter page
  ...Object.fromEntries(Object.entries(SCREENS).map(([key, cfg]) => [`/s/${key}`, { title: cfg.title, render: renderScreen(key) }])),
};

const root = document.getElementById('app');
let cleanup = null;
let navigationId = 0;
const CONTENT_LISTS = {
  '/courses': ['courses', 'courses'], '/s/chapterList': ['courses', 'chapters'], '/s/worklist': ['courses', 'work'],
  '/s/surveyList': ['exams', 'surveys'], '/s/surveypoolList': ['exams', 'pool'], '/s/khqslist': ['exams', 'questions'],
  '/s/selectVwResponse': ['exams', 'results'], '/s/productList': ['resources', 'books'],
};

async function navigate() {
  const currentId = ++navigationId;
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

  if (CONTENT_LISTS[path]) {
    const [area, tab] = CONTENT_LISTS[path];
    const params = new URLSearchParams({ tab });
    if (path === '/s/chapterList' && query.code2) params.set('code2', query.code2);
    if (path === '/s/surveypoolList' && query.svyno) params.set('svyno', query.svyno);
    window.location.replace(`#/content/${area}?${params}`);
    return;
  }

  const form = FORM_ROUTES.map((r) => ({ r, m: path.match(r.pattern) })).find((x) => x.m);
  const route = ROUTES[path] || (form && { title: form.r.title, render: (v) => form.r.render(v, form.m[1], query) });
  if (!route) { window.location.replace('#/dashboard'); return; }

  const view = mountShell(root, form ? form.r.menu : path);
  document.title = `${route.title} · AI LMS`;
  view.scrollTop = 0;
  try {
    const nextCleanup = await route.render(view, query);
    if (currentId !== navigationId) { nextCleanup?.(); return; }
    cleanup = nextCleanup;
  } catch (err) {
    if (currentId !== navigationId) return;
    view.innerHTML = `<div class="card error-box"></div>`;
    view.firstElementChild.textContent = err.message || '화면을 불러오지 못했습니다.';
  }
}

window.addEventListener('hashchange', navigate);
navigate();
