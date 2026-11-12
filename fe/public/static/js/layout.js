// App shell: topbar (logo, hamburger, user), sidebar menu, content area, footer.
import { api, auth } from './api.js';
import { MENU, groupOfRoute } from './menu.js';
import { el, esc } from './dom.js';

const COLLAPSED_KEY = 'ailms.sideCollapsed';
const OPEN_GROUPS_KEY = 'ailms.openGroups';
const THEME_KEY = 'ailms.theme';

const svg = (d) => `<svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${d}</svg>`;
const ICONS = {
  basic: svg('<rect x="3" y="3" width="18" height="18" rx="2"/><path d="M3 9h18M9 21V9"/>'),
  member: svg('<circle cx="9" cy="8" r="3.5"/><path d="M2.5 20c.8-3.5 3.4-5.5 6.5-5.5s5.7 2 6.5 5.5"/><path d="M16 4.5a3.5 3.5 0 0 1 0 7M18 14.8c1.8.7 3 2.5 3.5 5.2"/>'),
  course: svg('<path d="M3 9.5 12 4l9 5.5-9 5.5z"/><path d="M7 12v5c0 1.5 2.2 3 5 3s5-1.5 5-3v-5"/>'),
  payment: svg('<rect x="2.5" y="5" width="19" height="14" rx="2"/><path d="M2.5 10h19M6.5 15h4"/>'),
  exam: svg('<path d="M14 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z"/><path d="M14 3v6h6M8 13h8M8 17h5"/>'),
  book: svg('<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20V3H6.5A2.5 2.5 0 0 0 4 5.5z"/><path d="M4 19.5A2.5 2.5 0 0 0 6.5 22H20v-5"/>'),
  admission: svg('<path d="M9 3h6l1 3h3a2 2 0 0 1 2 2v12H3V8a2 2 0 0 1 2-2h3z"/><path d="M9 12h6M12 9v6M7 19v-2a3 3 0 0 1 3-3h4a3 3 0 0 1 3 3v2"/>'),
  learning: svg('<path d="M3 5.5A2.5 2.5 0 0 1 5.5 3H11v16H5.5A2.5 2.5 0 0 0 3 21z"/><path d="M21 5.5A2.5 2.5 0 0 0 18.5 3H13v16h5.5A2.5 2.5 0 0 1 21 21z"/>'),
  homework: svg('<path d="M7 3h10l3 3v15H4V3h3zM17 3v4h3M8 12l2 2 4-4M8 18h8"/>'),
  family: svg('<circle cx="8" cy="8" r="3"/><circle cx="17" cy="9" r="2.5"/><path d="M2 20v-2a6 6 0 0 1 12 0v2M15 15a5 5 0 0 1 7 5"/>'),
  ai: svg('<rect x="5" y="5" width="14" height="14" rx="3"/><path d="M9 9h6v6H9zM9 1v4M15 1v4M9 19v4M15 19v4M1 9h4M1 15h4M19 9h4M19 15h4"/>'),
  ops: svg('<path d="M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>'),
  biz: svg('<rect x="3" y="7" width="18" height="13" rx="2"/><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M3 13h18"/>'),
  stat: svg('<path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/>'),
};
const HAMBURGER = svg('<path d="M4 6h16M4 12h16M4 18h16"/>');
const TUTORIAL_VIDEO_URL = 'https://www.edumgt.co.kr/sample.mp4';

function readJson(key, fallback) {
  try { return JSON.parse(window.localStorage.getItem(key)) ?? fallback; } catch { return fallback; }
}
function writeJson(key, value) {
  try { window.localStorage.setItem(key, JSON.stringify(value)); } catch { /* storage unavailable */ }
}

function currentTheme() {
  try {
    const saved = window.localStorage.getItem(THEME_KEY);
    if (saved === 'light' || saved === 'dark') return saved;
  } catch { /* storage unavailable */ }
  return window.matchMedia?.('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
}

function applyTheme(theme) {
  document.documentElement.dataset.theme = theme;
  try { window.localStorage.setItem(THEME_KEY, theme); } catch { /* storage unavailable */ }
}

let shell = null;

/** Mounts the shell once and returns the content element; updates active menu state on each call. */
export function mountShell(root, route) {
  if (!shell || !root.contains(shell.content)) {
    shell = buildShell(root);
  }
  shell.setActive(route);
  shell.refreshAlerts();
  return shell.content;
}

export function unmountShell() {
  shell?.destroy();
  shell = null;
  document.body.classList.remove('side-collapsed', 'side-open');
}

function buildShell(root) {
  const user = auth.user || {};
  applyTheme(currentTheme());
  const openGroups = new Set(readJson(OPEN_GROUPS_KEY, []));
  if (readJson(COLLAPSED_KEY, false)) document.body.classList.add('side-collapsed');

  root.innerHTML = `
    <header class="topbar">
      <a class="brand" href="#/dashboard" aria-label="AI LMS 대시보드">
        <span class="logo-full admin-brand-lockup"><img class="admin-brand-mark" src="/static/img/ai-lms-mark.png" alt=""><span class="admin-brand-wordmark"><strong>AI</strong> LMS<small>LEARNING INTELLIGENCE · ADMIN</small></span></span>
        <img class="logo-icon" src="/static/img/ai-lms-mark.png" alt="AI LMS">
      </a>
      <button class="btn btn-ghost hamburger" type="button" aria-label="메뉴 접기/펼치기">${HAMBURGER}</button>
      <div class="spacer"></div>
      <div class="topbar-alerts" aria-label="상담 일정 알림" hidden>
        <a class="topbar-alert" href="#/calendar" data-alert="today"><span>오늘 상담</span><b>–</b></a>
        <a class="topbar-alert" href="#/calendar" data-alert="upcoming"><span>7일 내 상담</span><b>–</b></a>
        <a class="topbar-alert" href="#/calendar" data-alert="overdue"><span>지난 미완료</span><b>–</b></a>
        <a class="topbar-alert" href="#/intakes" data-alert="pending"><span>접수 대기</span><b>–</b></a>
      </div>
      <button class="tutorial-video-trigger" type="button" aria-haspopup="dialog" aria-label="사용법 영상 보기" title="사용법 영상 보기"><span aria-hidden="true">▶</span><span class="tutorial-video-trigger__full">사용법 영상</span><span class="tutorial-video-trigger__short">영상</span></button>
      <div class="user">
        <button class="btn btn-ghost theme-toggle" type="button" aria-label="다크 모드로 전환" aria-pressed="false" title="다크 모드로 전환"><span aria-hidden="true">◐</span><span>다크</span></button>
        <span>${esc(user.username || user.userid || '')}</span>
        <span class="role">${esc(user.usertype || '')}</span>
        <a class="btn btn-neutral" href="#/logout">로그아웃</a>
      </div>
    </header>
    <nav class="sidebar" aria-label="주 메뉴"></nav>
    <main class="content"></main>
    <footer class="app-footer">EDUMGT</footer>`;

  const nav = root.querySelector('.sidebar');
  const content = root.querySelector('.content');
  const alerts = root.querySelector('.topbar-alerts');
  let alertsLoading = false;
  let alertsDenied = false;
  async function refreshAlerts() {
    if (alertsLoading || alertsDenied) return;
    alertsLoading = true;
    try {
      const data = await api.get('/api/intakes/alerts');
      for (const [key, label] of [['today', '오늘 상담'], ['upcoming', '7일 내 상담'], ['overdue', '지난 미완료'], ['pending', '접수 대기']]) {
        const link = alerts.querySelector(`[data-alert="${key}"]`);
        const count = Math.max(0, Number(data[key]) || 0);
        link.querySelector('b').textContent = String(count);
        link.setAttribute('aria-label', `${label} ${count}건`);
        link.classList.toggle('is-risk', (key === 'overdue' || key === 'pending') && count > 0);
      }
      alerts.querySelector('[data-alert="today"]').title = `오늘 상담 ${data.today || 0}건 · 7일 내 ${data.upcoming || 0}건 · 지난 미완료 ${data.overdue || 0}건 · 접수 대기 ${data.pending || 0}건`;
      alerts.hidden = false;
    } catch (error) {
      if (error.status === 403) alertsDenied = true;
      alerts.hidden = true;
    } finally {
      alertsLoading = false;
    }
  }
  window.addEventListener('lms:consultations-changed', refreshAlerts);
  const themeToggle = root.querySelector('.theme-toggle');
  const syncThemeToggle = () => {
    const dark = document.documentElement.dataset.theme === 'dark';
    themeToggle.setAttribute('aria-pressed', String(dark));
    themeToggle.setAttribute('aria-label', dark ? '화이트 모드로 전환' : '다크 모드로 전환');
    themeToggle.title = dark ? '화이트 모드로 전환' : '다크 모드로 전환';
    themeToggle.lastElementChild.textContent = dark ? '화이트' : '다크';
  };
  syncThemeToggle();
  themeToggle.addEventListener('click', () => { applyTheme(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark'); syncThemeToggle(); });
  let closeTutorialVideo = null;
  root.querySelector('.tutorial-video-trigger').addEventListener('click', (event) => {
    closeTutorialVideo?.();
    closeTutorialVideo = openTutorialVideo(event.currentTarget, () => { closeTutorialVideo = null; });
  });

  MENU.forEach((group) => {
    const g = el(`
      <section class="nav-group" data-group="${group.id}">
        <button type="button" title="${esc(group.label)}">
          <span class="ico">${ICONS[group.id] || ''}</span>
          <span class="label">${esc(group.label)}</span>
          <span class="chev">▶</span>
        </button>
        <ul>${group.items.map((item) => `
          <li><a href="${item.route ? '#' + item.route : '/' + item.legacy}"
                 ${item.route ? `data-route="${item.route}"` : `data-legacy="${item.legacy}"`}>
            ${esc(item.label)}${item.legacy ? '<span class="tag">기존</span>' : ''}
          </a></li>`).join('')}
        </ul>
      </section>`);
    if (openGroups.has(group.id)) g.classList.add('open');

    g.querySelector('button').addEventListener('click', () => {
      if (document.body.classList.contains('side-collapsed')) {
        // In the icon rail, a group click expands the sidebar with that group open.
        document.body.classList.remove('side-collapsed');
        writeJson(COLLAPSED_KEY, false);
        openOnly(group.id);
        return;
      }
      if (g.classList.contains('open')) setOpen(group.id, false); else openOnly(group.id);
    });
    nav.appendChild(g);
  });

  // Legacy screens: open via the JWT -> session bridge, keeping the group expanded for the way back.
  nav.addEventListener('click', async (e) => {
    const a = e.target.closest('a[data-legacy]');
    if (!a) return;
    e.preventDefault();
    openOnly(a.closest('.nav-group').dataset.group);
    try {
      await api.openLegacy(a.dataset.legacy);
    } catch (err) {
      alert(err.message);
    }
  });

  root.querySelector('.hamburger').addEventListener('click', () => {
    if (window.matchMedia('(max-width: 900px)').matches) {
      document.body.classList.toggle('side-open');
      return;
    }
    const collapsed = document.body.classList.toggle('side-collapsed');
    writeJson(COLLAPSED_KEY, collapsed);
  });

  function setOpen(groupId, open) {
    nav.querySelector(`[data-group="${groupId}"]`)?.classList.toggle('open', open);
    if (open) openGroups.add(groupId); else openGroups.delete(groupId);
    writeJson(OPEN_GROUPS_KEY, [...openGroups]);
  }

  /** Accordion like the legacy menu: one expanded group at a time. */
  function openOnly(groupId) {
    [...openGroups].filter((id) => id !== groupId).forEach((id) => setOpen(id, false));
    setOpen(groupId, true);
  }

  function setActive(route) {
    nav.querySelectorAll('a.active').forEach((a) => a.classList.remove('active'));
    const link = nav.querySelector(`a[data-route="${route}"]`);
    if (link) link.classList.add('active');
    // Keep the parent menu expanded so the selected sub-menu stays visible.
    const group = groupOfRoute(route);
    if (group) openOnly(group.id);
    document.body.classList.remove('side-open');
  }

  return { content, setActive, refreshAlerts, destroy: () => {
    closeTutorialVideo?.();
    window.removeEventListener('lms:consultations-changed', refreshAlerts);
  } };
}

function openTutorialVideo(opener, onClose) {
  const wrap = document.createElement('div');
  wrap.className = 'tutorial-video-modal';
  wrap.innerHTML = `
    <div class="tutorial-video-modal__backdrop" data-close></div>
    <section class="tutorial-video-modal__panel" role="dialog" aria-modal="true" aria-labelledby="tutorial-video-title">
      <header class="tutorial-video-modal__head">
        <div><span class="tutorial-video-modal__eyebrow">AI LMS GUIDE</span><h2 id="tutorial-video-title">사용법 영상</h2></div>
        <button class="tutorial-video-modal__close" type="button" data-close aria-label="영상 닫기">×</button>
      </header>
      <video class="tutorial-video-modal__player" controls playsinline preload="metadata" tabindex="0" aria-label="상담부터 학부모 리포트까지 사용법 영상">
        <source src="${TUTORIAL_VIDEO_URL}" type="video/mp4">
        브라우저에서 동영상을 재생할 수 없습니다.
      </video>
      <p class="tutorial-video-modal__error" role="alert" hidden>영상을 불러오지 못했습니다. <a href="${TUTORIAL_VIDEO_URL}" target="_blank" rel="noopener noreferrer">새 창에서 열기</a></p>
    </section>`;
  document.body.append(wrap);
  const video = wrap.querySelector('video');
  const closeButton = wrap.querySelector('.tutorial-video-modal__close');
  const previousOverflow = document.body.style.overflow;
  document.body.style.overflow = 'hidden';
  let closed = false;
  const close = () => {
    if (closed) return;
    closed = true;
    document.removeEventListener('keydown', onKey);
    window.removeEventListener('hashchange', close);
    video.pause();
    video.querySelector('source')?.removeAttribute('src');
    video.load();
    wrap.remove();
    document.body.style.overflow = previousOverflow;
    if (opener.isConnected) opener.focus();
    onClose();
  };
  const onKey = (event) => {
    if (event.key === 'Escape') { event.preventDefault(); close(); return; }
    if (event.key !== 'Tab') return;
    const last = wrap.querySelector('.tutorial-video-modal__error').hidden ? video : wrap.querySelector('.tutorial-video-modal__error a');
    if (event.shiftKey && document.activeElement === closeButton) { event.preventDefault(); last.focus(); }
    else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); closeButton.focus(); }
  };
  document.addEventListener('keydown', onKey);
  window.addEventListener('hashchange', close);
  wrap.querySelector('.tutorial-video-modal__backdrop').addEventListener('click', close);
  closeButton.addEventListener('click', close);
  video.addEventListener('error', () => { wrap.querySelector('.tutorial-video-modal__error').hidden = false; });
  closeButton.focus();
  video.play().catch(() => { /* controls remain available when autoplay is blocked */ });
  return close;
}
