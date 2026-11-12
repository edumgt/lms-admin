// Read-only detail panels for the account holder's My Page data.
import { esc, fmt } from './dom.js';

const ATT = { PRESENT: '출석', LATE: '지각', ABSENT: '결석', EXCUSED: '공결' };
const HW = { ASSIGNED: '풀기 전', SUBMITTED: '제출됨', REVIEWED: '검토 완료', COMPLETED: '피드백 도착' };
const AREA = { VOCAB: '어휘', GRAMMAR: '문법', READING: '독해', LISTENING: '듣기', WRITING: '쓰기' };
const REPORT = { DRAFT: '초안', APPROVED: '승인', SENT: '발송', FAILED: '발송 실패' };
const DAY = { MON: '월', TUE: '화', WED: '수', THU: '목', FRI: '금', SAT: '토', SUN: '일' };
const lessonTime = (session) => session.startTime ? `${String(session.startTime).slice(0, 5)}${session.endTime ? `~${String(session.endTime).slice(0, 5)}` : ''}` : '시간 미등록';

const value = (v) => esc(v === null || v === undefined || v === '' ? '-' : v);
const present = (v) => v !== null && v !== undefined;
const empty = (message) => `<p class="student-mypage__empty">${esc(message)}</p>`;
const badge = (label, tone = '') => `<span class="student-mypage__badge ${tone}">${esc(label)}</span>`;
const field = (label, content) => `<div class="student-mypage__field"><dt>${esc(label)}</dt><dd>${content}</dd></div>`;

function parse(raw, fallback) {
  try { return raw ? JSON.parse(raw) : fallback; } catch { return fallback; }
}

function overview(data) {
  const student = data.student || {};
  const attendance = data.attendance30d || {};
  const homework = data.homeworkCounts || {};
  const diagnosis = data.diagnosis;
  const days = String(student.weekdays || '').split(',').map((day) => DAY[day] || day).filter(Boolean).join('·');
  const classMeta = [days, student.startTime && `${student.startTime}~${student.endTime || ''}`, student.teacherName && `${student.teacherName} 선생님`].filter(Boolean).join(' · ');
  const tiles = [
    ['반', student.className || '배정 전', classMeta],
    ['레벨', student.levelCode || '-', diagnosis?.confirmedAt ? `진단 확정 ${fmt.date(diagnosis.confirmedAt)}` : '확정된 진단 없음'],
    ['최근 30일 출결', `${attendance.PRESENT || 0}회 출석`, `지각 ${attendance.LATE || 0} · 결석 ${attendance.ABSENT || 0} · 공결 ${attendance.EXCUSED || 0}`],
    ['풀기 전 숙제', `${homework.todo || 0}건`, `마감 지남 ${homework.overdue || 0} · 48시간 내 마감 ${homework.dueSoon || 0}`],
  ];
  const areas = parse(diagnosis?.weakAreasJson, []);
  const recentSessions = (data.sessions || []).filter((session) => session.status).slice(0, 8);
  const tests = (data.dailyTests || []).slice(0, 8);
  const reports = data.reports || [];
  return `<div class="student-mypage">
    <div class="student-mypage__tiles">${tiles.map(([label, main, sub]) => `<div class="student-mypage__tile"><span>${esc(label)}</span><strong>${esc(main)}</strong><small>${esc(sub || ' ')}</small></div>`).join('')}</div>
    <div class="student-mypage__two-col">
      <section class="student-mypage__card"><h3>레벨테스트 진단</h3>${diagnosis ? `<p class="student-mypage__lead">${value(diagnosis.summaryText)}</p>
        <div class="student-mypage__meta">${[diagnosis.testTitle, diagnosis.takenAt && `응시 ${fmt.date(diagnosis.takenAt)}`, diagnosis.confirmedAt && `확정 ${fmt.date(diagnosis.confirmedAt)}`].filter(Boolean).map(esc).join(' · ')}</div>
        ${areas.length ? `<div class="student-mypage__areas">${areas.map((area) => `<div><span>${esc(area.label || AREA[area.area] || area.area || '-')}</span><b>${value(area.pct)}%</b><small>레벨 ${value(area.level)}</small></div>`).join('')}</div>` : ''}` : empty('확정된 진단서가 없습니다.')}</section>
      <section class="student-mypage__card"><h3>최근 출결 · 데일리 테스트</h3>
        ${recentSessions.length || tests.length ? `<ul class="student-mypage__list">${recentSessions.map((session) => `<li><span>${value(session.sessionDate)} ${value(lessonTime(session))} · ${value(session.topic || session.className)}${session.recordedAt ? `<small> · 입력 ${value(fmt.datetime(session.recordedAt))}</small>` : ''}</span>${badge(ATT[session.status] || session.status)}${session.note ? `<small>${value(session.note)}</small>` : ''}</li>`).join('')}${tests.map((test) => `<li><span>${value(test.takenAt)} · ${value(test.testName)} (${esc(AREA[test.areaCode] || test.areaCode || '-')})</span><b>${value(test.score)} / ${value(test.maxScore)}</b></li>`).join('')}</ul>` : empty('출결·테스트 기록이 없습니다.')}</section>
    </div>
    <section class="student-mypage__card"><h3>학습 리포트 <small>${reports.length}건</small></h3>
      ${reports.length ? reports.map((report) => `<details class="student-mypage__details"><summary><span>${value(report.periodFrom)} ~ ${value(report.periodTo)}</span>${badge(REPORT[report.status] || report.status)}<small>생성 ${value(fmt.date(report.createdAt))}</small></summary><div class="student-mypage__detail-body">${report.finalText ? `<p>${value(report.finalText)}</p>` : empty('확정된 본문이 없습니다.')}${report.approvedAt ? `<small>승인 ${value(fmt.datetime(report.approvedAt))}</small>` : ''}${report.viewedAt ? `<small> · 열람 ${value(fmt.datetime(report.viewedAt))}</small>` : ''}</div></details>`).join('') : empty('학습 리포트가 없습니다.')}
    </section>
  </div>`;
}

function attendance(data) {
  const sessions = data.sessions || [];
  const tests = data.dailyTests || [];
  const months = [...new Set([String(data.today || '').slice(0, 7), ...sessions.map((x) => String(x.sessionDate).slice(0, 7)), ...tests.map((x) => String(x.takenAt).slice(0, 7))].filter(Boolean))].sort().reverse();
  const row = (session) => {
    const state = session.sessionStatus === 'CANCELLED' ? '휴강' : session.status ? ATT[session.status] || session.status : session.sessionDate > data.today ? '수업 예정' : '기록 전';
    return `<li><div><strong>${value(session.sessionDate)} ${value(lessonTime(session))} · ${value(session.className)} ${value(session.sessionNo)}회차</strong><p>${value(session.topic || '수업 주제 없음')}</p>${session.material ? `<small>교재·범위: ${value(session.material)}</small>` : ''}${session.homeworkPlan ? `<small>숙제 계획: ${value(session.homeworkPlan)}</small>` : ''}${session.note ? `<small>출결 메모: ${value(session.note)}</small>` : ''}${session.recordedAt ? `<small>출결 입력: ${value(fmt.datetime(session.recordedAt))}</small>` : ''}</div>${badge(state)}</li>`;
  };
  return `<div class="student-mypage">${months.map((month, index) => {
    const group = sessions.filter((x) => String(x.sessionDate).startsWith(month));
    const exams = tests.filter((x) => String(x.takenAt).startsWith(month));
    const counts = Object.fromEntries(Object.keys(ATT).map((status) => [status, group.filter((x) => x.status === status).length]));
    const recorded = Object.values(counts).reduce((sum, count) => sum + count, 0);
    const rate = recorded ? `${Math.round((counts.PRESENT + counts.LATE) * 1000 / recorded) / 10}%` : '-';
    return `<details class="student-mypage__month" ${index === 0 ? 'open' : ''}><summary><strong>${esc(month.replace('-', '년 '))}월</strong><span>출석률 ${rate} · 출석 ${counts.PRESENT} · 지각 ${counts.LATE} · 결석 ${counts.ABSENT} · 공결 ${counts.EXCUSED}</span></summary>
      <div class="student-mypage__month-body"><h3>수업 기록 <small>${group.length}건</small></h3>${group.length ? `<ul class="student-mypage__records">${group.map(row).join('')}</ul>` : empty('이 달의 수업이 없습니다.')}
      <h3>데일리 테스트 <small>${exams.length}건</small></h3>${exams.length ? `<ul class="student-mypage__records">${exams.map((test) => `<li><div><strong>${value(test.takenAt)} · ${value(test.testName)}</strong><small>영역: ${esc(AREA[test.areaCode] || test.areaCode || '-')}</small></div><b>${value(test.score)} / ${value(test.maxScore)}점</b></li>`).join('')}</ul>` : empty('이 달의 테스트가 없습니다.')}</div></details>`;
  }).join('')}</div>`;
}

function homework(data) {
  const list = data.homework || [];
  const counts = data.homeworkCounts || {};
  return `<div class="student-mypage"><p class="student-mypage__notice">풀어야 할 숙제 <b>${value(counts.todo || 0)}건</b> · 마감 지난 숙제 <b>${value(counts.overdue || 0)}건</b></p>
    ${list.length ? list.map((assignment) => {
      const content = parse(assignment.contentJson, {});
      const items = Array.isArray(content.items) ? content.items : [];
      const answers = parse(assignment.answersJson, []);
      const mine = Object.fromEntries((Array.isArray(answers) ? answers : []).map((answer) => [answer.no, answer]));
      const reviewed = ['REVIEWED', 'COMPLETED'].includes(assignment.status);
      const status = Number(assignment.overdue) ? '마감 지남' : HW[assignment.status] || assignment.status;
      const meta = [AREA[assignment.areaCode] || assignment.areaCode, assignment.itemCount && `${assignment.itemCount}문항`, assignment.dueAt && `마감 ${fmt.datetime(assignment.dueAt)}`, Number(assignment.late) && '늦게 제출', reviewed && present(assignment.score) && `${assignment.score} / ${assignment.maxScore}점`].filter(Boolean).join(' · ');
      return `<details class="student-mypage__details"><summary>${badge(status, Number(assignment.overdue) ? 'is-overdue' : '')}<span><strong>${value(assignment.title)}</strong><small>${esc(meta)}</small></span></summary><div class="student-mypage__detail-body">
        <dl class="student-mypage__facts">${field('배포', value(fmt.datetime(assignment.assignedAt)))}${field('마감', value(fmt.datetime(assignment.dueAt)))}${field('제출', value(fmt.datetime(assignment.submittedAt)))}${field('점수', reviewed && present(assignment.score) ? `${value(assignment.score)} / ${value(assignment.maxScore)}` : '-')}</dl>
        ${assignment.feedbackStatus === 'PUBLISHED' && assignment.feedbackText ? `<div class="student-mypage__feedback"><strong>선생님 피드백</strong><p>${value(assignment.feedbackText)}</p></div>` : ''}
        <h4>문항 · 답안</h4>${items.length ? `<ol class="student-mypage__questions">${items.map((item) => { const answer = mine[item.no] || {}; return `<li><strong>${value(item.question)}</strong>${Array.isArray(item.choices) && item.choices.length ? `<small>선택지: ${item.choices.map((choice, index) => `${index + 1}. ${choice}`).map(esc).join(' · ')}</small>` : ''}<small>학생 답안: ${value(answer.answer)}${reviewed && present(answer.correct) ? ` · ${answer.correct ? '정답' : '오답'}` : ''}</small>${reviewed && item.answer ? `<small>정답: ${value(item.answer)}</small>` : ''}</li>`; }).join('')}</ol>` : empty('문항 정보가 없습니다.')}
      </div></details>`;
    }).join('') : empty('배포된 숙제가 없습니다.')}
  </div>`;
}

function purchases(kind, items) {
  const period = kind === 'courses';
  return `<div class="student-mypage">${items.length ? `<div class="student-mypage__table-wrap"><table class="student-mypage__table"><thead><tr><th>주문번호</th><th>주문일</th><th>${period ? '강좌' : kind === 'tests' ? '시험' : '교재'}</th>${period ? '<th>수강기간</th>' : kind === 'books' ? '<th>수량</th>' : ''}<th>결제금액</th><th>상태</th></tr></thead><tbody>${items.map((item) => `<tr><td>${value(item.orderId)}</td><td>${value(item.date)}</td><td>${value(item.name)}</td>${period ? `<td>${value(item.startDate)} ~ ${value(item.endDate)}</td>` : kind === 'books' ? `<td>${value(item.amount)}</td>` : ''}<td>${esc(fmt.won(item.price))}</td><td>${value(item.status || '완료')}</td></tr>`).join('')}</tbody></table></div>` : empty('구매 내역이 없습니다.')}</div>`;
}

export function studentMyPageTabs(data) {
  if (!data) return [];
  const tabs = data.linked ? [
    { title: '학원 학습 현황', html: overview(data) },
    { title: '출결', html: attendance(data) },
    { title: `숙제 (${data.homeworkCounts?.todo || 0})`, html: homework(data) },
  ] : [];
  const purchased = data.purchases || {};
  return [...tabs,
    { title: '강좌 구매내역', html: purchases('courses', purchased.courses || []) },
    { title: '시험 구매내역', html: purchases('tests', purchased.tests || []) },
    { title: '교재 구매내역', html: purchases('books', purchased.books || []) },
  ];
}
