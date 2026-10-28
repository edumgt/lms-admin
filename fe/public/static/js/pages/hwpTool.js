// PDF/HWP 관리 (replaces product/hwpdev1.jsp): upload an Excel file, the BE's hwpdev2 builds the document
// and returns a result page; its output text is shown here.
import { api, auth } from '../api.js';
import { esc } from '../dom.js';

export function renderHwpTool(view) {
  view.innerHTML = `
    <div class="page-head"><div><h1>PDF, HWP 관리</h1><p>문항 엑셀 파일을 올리면 HWP/PDF 문서를 생성합니다.</p></div></div>
    <form class="card form-grid" novalidate>
      <label for="h-file">엑셀 파일 <span class="req">*</span></label>
      <div><input id="h-file" type="file" name="upexfile" accept=".xls,.xlsx" required><p class="hint">모든 셀은 텍스트 형식이어야 합니다.</p></div>
      <p class="form-error" role="alert"></p>
      <div class="form-actions"><button class="btn btn-primary" type="submit">문서 생성</button></div>
    </form>
    <div class="card" id="result" hidden><h2>결과</h2><div id="output" class="hwp-output"></div></div>`;

  const form = view.querySelector('form');
  const error = form.querySelector('.form-error');
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    error.textContent = '';
    if (!form.upexfile.files.length) { error.textContent = '엑셀 파일을 선택하세요.'; return; }
    const btn = form.querySelector('button[type=submit]');
    btn.disabled = true;
    try {
      await api.post('/api/auth/legacy-session');
      const res = await fetch('/hwpdev2', { method: 'POST', body: new FormData(form), credentials: 'same-origin', headers: { Authorization: `Bearer ${auth.token}` } });
      if (!res.ok) throw new Error(`문서를 생성하지 못했습니다. (${res.status})`);
      const html = await res.text();
      const doc = new DOMParser().parseFromString(html, 'text/html');
      // the legacy result page prints ${output} inside the content card; show that part only
      const body = doc.querySelector('.content-body') || doc.querySelector('.box') || doc.body;
      const links = [...body.querySelectorAll('a[href]')].map((a) => `<a class="btn btn-neutral" href="${esc(a.getAttribute('href'))}" target="_blank" rel="noopener">${esc(a.textContent.trim() || '다운로드')}</a>`).join(' ');
      view.querySelector('#output').innerHTML = `<pre>${esc(body.textContent.trim())}</pre>${links}`;
      view.querySelector('#result').hidden = false;
    } catch (err) {
      error.textContent = err.message;
    } finally {
      btn.disabled = false;
    }
  });
}
