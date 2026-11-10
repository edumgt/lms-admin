```javascript
// fe/public/static/js/layout.js

const COLLAPSED_KEY = 'sidebar-collapsed';
const RAIL_KEY = 'sidebar-rail';
const SHEET_KEY = 'sidebar-sheet';

const SIDEBAR_STATES = {
  OPEN: 'open',
  RAIL: 'rail',
  SHEET: 'sheet',
  CLOSED: 'closed',
};

const SIDEBAR_WIDTHS = {
  open: 248,
  rail: 68,
};

function prefersReducedMotion() {
  return window.matchMedia('(prefers-reduced-motion: reduce)').matches;
}

function writeJson(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // ignore
  }
}

function readJson(key, fallback) {
  try {
    const v = localStorage.getItem(key);
    if (!v) return fallback;
    return JSON.parse(v);
  } catch {
    return fallback;
  }
}

function setBodyLnbState(state) {
  document.body.setAttribute('data-lnb', state);
}

function getStoredSidebarState() {
  // Determine stored state priority: sheet (mobile overlay) > rail > collapsed (closed)
  if (readJson(SHEET_KEY, false)) return SIDEBAR_STATES.SHEET;
  if (readJson(RAIL_KEY, false)) return SIDEBAR_STATES.RAIL;
  if (readJson(COLLAPSED_KEY, false)) return SIDEBAR_STATES.CLOSED;
  return SIDEBAR_STATES.OPEN;
}

function saveSidebarState(state) {
  // Save all keys accordingly
  writeJson(SHEET_KEY, state === SIDEBAR_STATES.SHEET);
  writeJson(RAIL_KEY, state === SIDEBAR_STATES.RAIL);
  writeJson(COLLAPSED_KEY, state === SIDEBAR_STATES.CLOSED);
}

function isMobile() {
  return window.innerWidth < 1024;
}

function applySidebarState(state) {
  const body = document.body;
  // Remove all related classes
  body.classList.remove('side-collapsed', 'side-open', 'side-rail', 'side-sheet');

  switch (state) {
    case SIDEBAR_STATES.OPEN:
      // desktop open: no collapsed or rail class
      setBodyLnbState(SIDEBAR_STATES.OPEN);
      break;
    case SIDEBAR_STATES.RAIL:
      body.classList.add('side-rail');
      setBodyLnbState(SIDEBAR_STATES.RAIL);
      break;
    case SIDEBAR_STATES.SHEET:
      body.classList.add('side-open', 'side-sheet');
      setBodyLnbState(SIDEBAR_STATES.SHEET);
      break;
    case SIDEBAR_STATES.CLOSED:
      body.classList.add('side-collapsed');
      setBodyLnbState(SIDEBAR_STATES.CLOSED);
      break;
  }
}

function getCurrentSidebarState() {
  const body = document.body;
  if (body.classList.contains('side-sheet')) return SIDEBAR_STATES.SHEET;
  if (body.classList.contains('side-rail')) return SIDEBAR_STATES.RAIL;
  if (body.classList.contains('side-collapsed')) return SIDEBAR_STATES.CLOSED;
  return SIDEBAR_STATES.OPEN;
}

function toggleSidebarState() {
  if (isMobile()) {
    // On mobile toggle sheet open/close
    const current = getCurrentSidebarState();
    if (current === SIDEBAR_STATES.SHEET) {
      closeMobileSidebar();
    } else {
      openMobileSidebar();
    }
  } else {
    // Desktop cycle states: open -> rail -> closed -> open
    const current = getCurrentSidebarState();
    let next;
    switch (current) {
      case SIDEBAR_STATES.OPEN:
        next = SIDEBAR_STATES.RAIL;
        break;
      case SIDEBAR_STATES.RAIL:
        next = SIDEBAR_STATES.CLOSED;
        break;
      case SIDEBAR_STATES.CLOSED:
      default:
        next = SIDEBAR_STATES.OPEN;
        break;
    }
    applySidebarState(next);
    saveSidebarState(next);
  }
}

function openMobileSidebar() {
  applySidebarState(SIDEBAR_STATES.SHEET);
  saveSidebarState(SIDEBAR_STATES.SHEET);
  trapFocusOnSidebar();
  showMobileOverlayDim();
  updateTriggerAria(true);
}

function closeMobileSidebar() {
  applySidebarState(SIDEBAR_STATES.CLOSED);
  saveSidebarState(SIDEBAR_STATES.CLOSED);
  releaseFocusTrap();
  hideMobileOverlayDim();
  updateTriggerAria(false);
}

function updateTriggerAria(expanded) {
  const trigger = document.querySelector('.hamburger');
  if (!trigger) return;
  trigger.setAttribute('aria-expanded', expanded ? 'true' : 'false');
}

function trapFocusOnSidebar() {
  const sidebar = document.querySelector('.sidebar');
  if (!sidebar) return;
  sidebar.setAttribute('tabindex', '-1');
  sidebar.focus();

  // Simple focus trap implementation
  function handleFocusTrap(e) {
    const focusableElements = sidebar.querySelectorAll('a, button, input, select, textarea, [tabindex]:not([tabindex="-1"])');
    const firstEl = focusableElements[0];
    const lastEl = focusableElements[focusableElements.length - 1];
    if (e.key === 'Tab') {
      if (e.shiftKey) {
        if (document.activeElement === firstEl) {
          e.preventDefault();
          lastEl.focus();
        }
      } else {
        if (document.activeElement === lastEl) {
          e.preventDefault();
          firstEl.focus();
        }
      }
    }
  }
  sidebar._focusTrapHandler = handleFocusTrap;
  sidebar.addEventListener('keydown', handleFocusTrap);
}

function releaseFocusTrap() {
  const sidebar = document.querySelector('.sidebar');
  if (!sidebar) return;
  sidebar.removeAttribute('tabindex');
  if (sidebar._focusTrapHandler) {
    sidebar.removeEventListener('keydown', sidebar._focusTrapHandler);
    delete sidebar._focusTrapHandler;
  }
}

function showMobileOverlayDim() {
  let dim = document.querySelector('.sidebar-dim');
  if (!dim) {
    dim = document.createElement('div');
    dim.className = 'sidebar-dim fixed inset-0 bg-black bg-opacity-50 z-30';
    document.body.appendChild(dim);
    dim.addEventListener('click', closeMobileSidebar);
  }
  dim.style.display = 'block';
}

function hideMobileOverlayDim() {
  const dim = document.querySelector('.sidebar-dim');
  if (dim) {
    dim.style.display = 'none';
  }
}

function setupSidebarCloseHandlers() {
  // Close button inside sidebar for mobile sheet mode
  let closeBtn = document.querySelector('.sidebar-close-btn');
  if (!closeBtn) {
    closeBtn = document.createElement('button');
    closeBtn.type = 'button';
    closeBtn.className = 'sidebar-close-btn absolute top-2 right-2 p-2 text-gray-500 hover:text-gray-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-500';
    closeBtn.setAttribute('aria-label', '사이드바 닫기');
    closeBtn.innerHTML = '&times;';
    const sidebar = document.querySelector('.sidebar');
    if (sidebar) sidebar.appendChild(closeBtn);
    closeBtn.addEventListener('click', closeMobileSidebar);
  }
}

function handleEscKey(e) {
  if (e.key === 'Escape') {
    if (getCurrentSidebarState() === SIDEBAR_STATES.SHEET) {
      closeMobileSidebar();
    }
  }
}

function handleShortcutKeys(e) {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'b') {
    e.preventDefault();
    toggleSidebarState();
  }
  if (e.altKey && e.key.toLowerCase() === 'm') {
    e.preventDefault();
    toggleSidebarState();
  }
}

function initSidebar() {
  // Initialize sidebar state from localStorage
  let state = getStoredSidebarState();

  // If mobile but state is not sheet, force closed
  if (isMobile() && state !== SIDEBAR_STATES.SHEET) {
    state = SIDEBAR_STATES.CLOSED;
  }

  applySidebarState(state);
  saveSidebarState(state);
  updateTriggerAria(state === SIDEBAR_STATES.SHEET);

  setupSidebarCloseHandlers();

  // Add event listeners
  const trigger = document.querySelector('.hamburger');
  if (trigger) {
    trigger.setAttribute('aria-controls', 'sidebar');
    trigger.setAttribute('aria-expanded', state === SIDEBAR_STATES.SHEET ? 'true' : 'false');
    trigger.addEventListener('click', () => {
      toggleSidebarState();
    });
  }

  // Close sidebar on menu item click in mobile sheet mode
  const nav = document.querySelector('.sidebar');
  if (nav) {
    nav.addEventListener('click', (e) => {
      const link = e.target.closest('a');
      if (!link) return;
      if (getCurrentSidebarState() === SIDEBAR_STATES.SHEET) {
        closeMobileSidebar();
      }
    });
  }

  // Keyboard shortcuts
  window.addEventListener('keydown', handleShortcutKeys);
  window.addEventListener('keydown', handleEscKey);

  // Handle window resize to switch modes
  window.addEventListener('resize', () => {
    const current = getCurrentSidebarState();
    if (isMobile()) {
      if (current !== SIDEBAR_STATES.SHEET && current !== SIDEBAR_STATES.CLOSED) {
        applySidebarState(SIDEBAR_STATES.CLOSED);
        saveSidebarState(SIDEBAR_STATES.CLOSED);
        updateTriggerAria(false);
      }
    } else {
      if (current === SIDEBAR_STATES.SHEET) {
        applySidebarState(SIDEBAR_STATES.OPEN);
        saveSidebarState(SIDEBAR_STATES.OPEN);
        updateTriggerAria(false);
      }
    }
  });

  // Apply transition styles respecting prefers-reduced-motion
  const sidebar = document.querySelector('.sidebar');
  if (sidebar) {
    if (!prefersReducedMotion()) {
      sidebar.style.transition = 'width 200ms ease-out, transform 200ms ease-out';
    } else {
      sidebar.style.transition = 'none';
    }
  }
}

// Initialize sidebar on DOMContentLoaded or immediately if already loaded
if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', initSidebar);
} else {
  initSidebar();
}
```

```javascript
// fe/public/static/js/app.js

// Modify buildShell to update hamburger button aria attributes and icons according to viewport

function buildShell(root) {
  const user = auth.user || {};
  applyTheme(currentTheme());
  const openGroups = new Set(readJson(OPEN_GROUPS_KEY, []));
  // Remove old collapsed class usage
  // We'll use data-lnb attribute and classes managed by layout.js

  root.innerHTML = `
    <header class="topbar">
      <a class="brand" href="#/dashboard" aria-label="AI LMS 대시보드">
        <span class="logo-full admin-brand-lockup"><img class="admin-brand-mark" src="/static/img/ai-lms-mark.png" alt=""><span class="admin-brand-wordmark"><strong>AI</strong> LMS<small>LEARNING INTELLIGENCE · ADMIN</small></span></span>
        <img class="logo-icon" src="/static/img/ai-lms-mark.png" alt="AI LMS">
      </a>
      <button class="btn btn-ghost hamburger" type="button" aria-label="메뉴 접기/펼치기" aria-controls="sidebar" aria-expanded="false" title="메뉴 접기/펼치기">
        <span class="icon-desktop" aria-hidden="true">${PANEL_ICON}</span>
        <span class="icon-mobile hidden" aria-hidden="true">${HAMBURGER}</span>
      </button>
      <div class="spacer"></div>
      <div class="user">
        <button class="btn btn-ghost theme-toggle" type="button" aria-label="다크 모드로 전환" aria-pressed="false" title="다크 모드로 전환"><span aria-hidden="true">◐</span><span>다크</span></button>
        <span>${esc(user.username || user.userid || '')}</span>
        <span class="role">${esc(user.usertype || '')}</span>
        <a class="btn btn-neutral" href="#/logout">로그아웃</a>
      </div>
    </header>
    <nav id="sidebar" class="sidebar" aria-label="주 메뉴"></nav>
    <main class="content"></main>
    <footer class="app-footer">EDUMGT</footer>`;

  // Update hamburger icon visibility on resize
  function updateHamburgerIcon() {
    const btn = root.querySelector('.hamburger');
    if (!btn) return;
    const isMobileView = window.innerWidth < 1024;
    btn.setAttribute('aria-expanded', document.body.getAttribute('data-lnb') === 'sheet' ? 'true' : 'false');
    btn.title = '메뉴 접기/펼치기';
    const iconDesktop = btn.querySelector('.icon-desktop');
    const iconMobile = btn.querySelector('.icon-mobile');
    if (isMobileView) {
      iconDesktop.classList.add('hidden');
      iconMobile.classList.remove('hidden');
    } else {
      iconDesktop.classList.remove('hidden');
      iconMobile.classList.add('hidden');
    }
  }

  window.addEventListener('resize', updateHamburgerIcon);
  updateHamburgerIcon();

  // The rest of the existing code for menu groups, theme toggle, etc.
  // ...

  // Existing menu group open/close logic remains unchanged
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
      if (document.body.classList.contains('side-rail')) {
        // In the icon rail, a group click expands the sidebar with that group open.
        document.body.classList.remove('side-rail');
        writeJson(RAIL_KEY, false);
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

  function setOpen(groupId, open) {
    nav.querySelector(`[data-group="${groupId}"]`)?.classList.toggle('open', open);
    if (open) openGroups.add(groupId); else openGroups.delete(groupId);
    writeJson(OPEN_GROUPS_KEY, [...openGroups]);
  }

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
```
