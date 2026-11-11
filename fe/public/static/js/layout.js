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
  ops: svg('<path d="M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>'),
  biz: svg('<rect x="3" y="7" width="18" height="13" rx="2"/><path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2M3 13h18"/>'),
  stat: svg('<path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/>'),
};
const HAMBURGER = svg('<path d="M4 6h16M4 12h16M4 18h16"/>');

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
  return shell.content;
}

export function unmountShell() {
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

  return { content, setActive };
}
