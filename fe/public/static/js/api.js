// REST client for the BE (/api/**, reached through the nginx proxy) + JWT storage.

const TOKEN_KEY = 'ailms.token';
const USER_KEY = 'ailms.user';

function store() {
  try { return window.localStorage; } catch { return null; }
}

export const auth = {
  get token() { return store()?.getItem(TOKEN_KEY) || null; },
  get user() {
    try { return JSON.parse(store()?.getItem(USER_KEY) || 'null'); } catch { return null; }
  },
  save(token, user) {
    store()?.setItem(TOKEN_KEY, token);
    store()?.setItem(USER_KEY, JSON.stringify(user));
  },
  clear() {
    store()?.removeItem(TOKEN_KEY);
    store()?.removeItem(USER_KEY);
  },
  /** True when a token exists and its exp claim is still in the future. */
  isValid() {
    const t = this.token;
    if (!t) return false;
    try {
      const payload = JSON.parse(atob(t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return typeof payload.exp === 'number' && payload.exp * 1000 > Date.now();
    } catch {
      return false;
    }
  },
};

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

async function request(method, path, { query, body } = {}) {
  const url = new URL(path, window.location.origin);
  if (query) {
    Object.entries(query).forEach(([k, v]) => {
      // keep empty strings: several legacy controllers call .equals() on parameters they expect to be present
      if (v !== undefined && v !== null) url.searchParams.set(k, v);
    });
  }
  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (auth.token) headers.Authorization = `Bearer ${auth.token}`;

  const res = await fetch(url, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
    credentials: 'same-origin',
  });

  let data = null;
  try { data = await res.json(); } catch { /* empty body */ }

  if (res.status === 401 && path !== '/api/auth/login') {
    auth.clear();
    window.location.hash = '#/login';
  }
  if (!res.ok) {
    throw new ApiError(res.status, data?.message || `요청에 실패했습니다. (${res.status})`);
  }
  return data;
}

/** Multipart request used by REST form endpoints.  Do not set Content-Type: the browser adds
 * the multipart boundary for FormData. */
async function formRequest(method, path, formData) {
  const headers = { Accept: 'application/json' };
  if (auth.token) headers.Authorization = `Bearer ${auth.token}`;
  const res = await fetch(path, { method, headers, body: formData, credentials: 'same-origin' });
  let data = null;
  try { data = await res.json(); } catch { /* empty body */ }
  if (res.status === 401) {
    auth.clear();
    window.location.hash = '#/login';
  }
  if (!res.ok) throw new ApiError(res.status, data?.message || `요청에 실패했습니다. (${res.status})`);
  return data;
}

export const api = {
  get: (path, query) => request('GET', path, { query }),
  post: (path, body) => request('POST', path, { body }),
  put: (path, body) => request('PUT', path, { body }),
  patch: (path, body) => request('PATCH', path, { body }),
  del: (path) => request('DELETE', path),
  /** Authenticated binary GET (PDF …) opened in a new tab; the tab is opened first so popup blockers allow it. */
  async openBlob(path) {
    const tab = window.open('', '_blank');
    try {
      const res = await fetch(new URL(path, window.location.origin), { headers: auth.token ? { Authorization: `Bearer ${auth.token}` } : {}, credentials: 'same-origin' });
      if (!res.ok) {
        let message = `요청에 실패했습니다. (${res.status})`;
        try { message = (await res.json()).message || message; } catch { /* not json */ }
        throw new ApiError(res.status, message);
      }
      const url = URL.createObjectURL(await res.blob());
      if (tab) tab.location = url; else window.location.assign(url);
      setTimeout(() => URL.revokeObjectURL(url), 60000);
    } catch (err) {
      tab?.close();
      throw err;
    }
  },
  form: (method, path, formData) => formRequest(method, path, formData),
  /** Authenticated binary GET saved as a file (homework attachments …). */
  async download(path, fileName) {
    const res = await fetch(new URL(path, window.location.origin), { headers: auth.token ? { Authorization: `Bearer ${auth.token}` } : {}, credentials: 'same-origin' });
    if (!res.ok) {
      let message = `요청에 실패했습니다. (${res.status})`;
      try { message = (await res.json()).message || message; } catch { /* not json */ }
      throw new ApiError(res.status, message);
    }
    const url = URL.createObjectURL(await res.blob());
    const link = Object.assign(document.createElement('a'), { href: url, download: fileName || 'download' });
    document.body.append(link); link.click(); link.remove();
    setTimeout(() => URL.revokeObjectURL(url), 60000);
  },

  async login(userid, userpw) {
    const data = await request('POST', '/api/auth/login', { body: { userid, userpw } });
    auth.save(data.accessToken, data.user);
    return data.user;
  },

  /** Multipart POST to a legacy endpoint (reuses its persistence/upload code). Success = redirect or 2xx. */
  async postLegacy(url, formData) {
    await request('POST', '/api/auth/legacy-session'); // legacy code reads the admin from the session
    const res = await fetch(`/${url.replace(/^\//, '')}`, {
      method: 'POST', body: formData, credentials: 'same-origin', redirect: 'manual',
      headers: { Authorization: `Bearer ${auth.token}` },
    });
    if (res.type === 'opaqueredirect' || res.ok) return res;
    throw new Error(`저장하지 못했습니다. (${res.status}) 입력값을 확인하세요.`);
  },

  /** GET to a legacy endpoint that mutates (a few legacy screens use links for that). */
  async getLegacy(url) {
    await request('POST', '/api/auth/legacy-session');
    const res = await fetch(`/${url.replace(/^\//, '')}`, { credentials: 'same-origin', redirect: 'manual', headers: { Authorization: `Bearer ${auth.token}` } });
    if (res.type === 'opaqueredirect' || res.ok) return res;
    throw new Error(`처리하지 못했습니다. (${res.status})`);
  },

  async logout() {
    try { if (auth.token) await request('POST', '/api/auth/logout'); } catch { /* token may be expired */ }
    auth.clear();
  },

  /**
   * Opens a JSP screen that has not been migrated yet: the BE turns the JWT into the HttpSession
   * the legacy controllers expect, then the browser navigates there (same origin via nginx).
   */
  async openLegacy(path) {
    await request('POST', '/api/auth/legacy-session');
    window.location.href = '/' + path.replace(/^\//, '');
  },
};
