import { api } from '../api.js';
import { startLoginBackground } from '../login3d.js';

export function renderLogin(root) {
  root.innerHTML = `
    <div class="login-page">
      <canvas class="login-bg" aria-hidden="true"></canvas>
      <div class="login-card">
        <div class="login-brand" aria-label="AI LMS 관리자"><img src="/static/img/ai-lms-mark.png" alt=""><span><strong>AI</strong> LMS<small>LEARNING INTELLIGENCE · ADMIN</small></span></div>
        <form novalidate>
          <input class="input input-lg" name="userid" type="text" placeholder="아이디" autocomplete="username" aria-label="아이디" required>
          <input class="input input-lg" name="userpw" type="password" placeholder="비밀번호" autocomplete="current-password" aria-label="비밀번호" required>
          <p class="form-error" role="alert"></p>
          <button class="btn btn-primary btn-lg btn-block" type="submit">로그인</button>
        </form>
      </div>
    </div>
    <footer class="app-footer">EDUMGT</footer>`;

  const stopBackground = startLoginBackground(root.querySelector('.login-bg'));
  const form = root.querySelector('form');
  const error = root.querySelector('.form-error');
  const submit = form.querySelector('button');
  form.userid.focus();

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const userid = form.userid.value.trim();
    const userpw = form.userpw.value;
    if (!userid || !userpw) {
      error.textContent = '아이디와 비밀번호를 입력하세요.';
      (userid ? form.userpw : form.userid).focus();
      return;
    }
    submit.disabled = true;
    error.textContent = '';
    try {
      await api.login(userid, userpw);
      window.location.hash = '#/dashboard';
    } catch (err) {
      error.textContent = err.message;
      form.userpw.select();
    } finally {
      submit.disabled = false;
    }
  });

  return stopBackground;
}
