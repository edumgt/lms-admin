// Detail/form screens rendered by pages/legacyform.js (read via /api/screens, save via legacy endpoints).
import { fmt } from './dom.js';
import { studentMyPageTabs } from './studentMypage.js';

const q = (v) => encodeURIComponent(v ?? '');
const YN = (yes, no) => [['Y', yes], ['N', no]];
const img = (folder, key) => (r) => r[key] && `/admin/${folder}/${q(r[key])}`;

export const FORMS = {
  codes: {
    title: '코드', list: '#/s/usercodeList',
    read: { screen: 'usercodeRead', params: (id, qs) => ({ idx: id, code2: qs.code2 || '' }) },
    create: { screen: 'codetForm' },
    object: 'codet',
    save: 'codetSave',
    remove: { url: 'codeDelete', confirm: '코드 삭제 시 시스템에 영향을 줄 수 있습니다. 삭제하시겠습니까?' },
    hidden: (r) => ({ id: r.id, code1: r.code1 }),
    fields: [
      { name: 'code2', label: '중분류', help: '코드상 1차 분류' },
      { name: 'code3', label: '소분류', help: '코드상 2차 분류' },
      { name: 'code', label: '코드', required: true, readonly: 'edit', help: '10자 이내 영문자, 중복 불가' },
      { name: 'codename', label: '코드명칭', required: true },
    ],
  },

  banners: {
    title: '홈피 배너', list: '#/s/slbannerList',
    read: { screen: 'slbannerRead', params: (id) => ({ sn: id }) },
    create: { screen: 'slbannerForm' },
    object: 'hpbanner',
    save: 'slbannerSave',
    remove: { url: 'slbannerDelete', confirm: '홈페이지 전체에 영향을 줄 수 있습니다. 삭제하시겠습니까?' },
    hidden: (r) => ({ sn: r.sn }),
    fields: [
      { name: 'title', label: '대문구', required: true },
      { name: 'subtitle', label: '소문구' },
      { name: 'info', label: '배너 링크', placeholder: 'https://' },
      { name: 'img1file', label: '배너 이미지', type: 'file', accept: 'image/*', preview: (r) => r.img1 && `/admin/${q(r.img1)}` },
    ],
  },

  chapters: {
    title: '강의/과제', list: '#/s/chapterList',
    note: '강좌에 속한 동영상 강의 또는 과제입니다.',
    read: { screen: 'chapterRead', params: (id, qs) => ({ sn: id, code2: qs.code2 || '' }) },
    create: { screen: 'chapterForm', params: (id, qs) => ({ code2: qs.code2 || '' }) },
    object: 'cvo',
    apiResource: 'chapters', apiId: (r) => r.idx,
    save: 'chapterUp',       // the legacy screen posts edits to chapterUp and new items to chapterSave
    saveNew: 'chapterSave',
    remove: { url: 'chapterDelete', confirm: '강의/과제를 삭제하시겠습니까?' },
    hidden: (r, qs) => ({ sn: r.idx ?? '', idx: r.idx ?? '', leccode: r.leccode ?? qs.code2 ?? '', code2: qs.code2 ?? '', ord: r.ord ?? '' }),
    fields: [
      { name: 'mtype', label: '타입', type: 'select', options: [['URL', '동영상강의'], ['WORK', '과제']] },
      { name: 'title', label: '제목', required: true },
      { name: 'url', label: 'URL', placeholder: '동영상 URL (YouTube 등)' },
      { name: 'time', label: '러닝타임(분)', type: 'number' },
      { name: 'sample', label: '맛보기 여부', type: 'select', options: YN('맛보기', '맛보기 아님'), default: 'N' },
      { name: 'html', label: '과제 설명', type: 'textarea', rows: 5 },
      { name: 'imgfile', label: '과제 파일', type: 'file', preview: img('data/lecimg', 'upfile_name') },
    ],
  },

  products: {
    title: '교재', list: '#/s/productList',
    read: { screen: 'productRead', params: (id) => ({ prdcode: id }) },
    create: { screen: 'productForm' },
    object: 'faqinfo',
    apiResource: 'products', apiId: (r) => r.prdcode,
    save: 'productSave',
    remove: { url: (r) => `bkDelete?prdcode=${q(r.prdcode)}`, confirm: '교재를 삭제하시겠습니까?' },
    hidden: (r) => ({ sn: r.sn ?? '', prdcode: r.prdcode ?? '' }),
    fields: [
      { name: 'prdname', label: '교재명', required: true },
      { name: 'catcode', label: '분류', type: 'select', placeholder: '::선택::', options: { list: 'catlist', value: 'catcode', label: 'catname' } },
      { name: 'sellprice', label: '판매가', type: 'number' },
      { name: 'conprice', label: '원가', type: 'number' },
      { name: 'pirnt', label: '프린트물 여부', type: 'select', options: YN('프린트물', '프린트물 아님'), default: 'N' },
      { name: 'showset', label: '노출 여부', type: 'select', placeholder: '::선택::', options: YN('노출', '비노출') },
      { name: 'main_view', label: '메인 노출', type: 'select', placeholder: '::선택::', options: YN('메인 노출', '메인 비노출') },
      { name: 'info_value1', label: '페이지 수' },
      { name: 'info_value2', label: '주요 내용' },
      { name: 'info_value3', label: '파일 포맷' },
      { name: 'info_value5', label: '교재 소개', type: 'textarea', rows: 4 },
      { name: 'cosimg1file', label: '소배너', type: 'file', accept: 'image/*', preview: img('data/prdimg', 'prdimg_r') },
      { name: 'cosimg5file', label: '대배너', type: 'file', accept: 'image/*', preview: img('data/prdimg', 'prdimg_s5') },
      { name: 'cosimg4file', label: 'PDF 파일', type: 'file', accept: 'application/pdf', preview: img('data/prdimg', 'prdimg_s1') },
      { name: 'cosimg2file', label: '이미지 2', type: 'file', accept: 'image/*', preview: img('data/prdimg', 'prdimg_m1') },
      { name: 'cosimg3file', label: '이미지 3', type: 'file', accept: 'image/*', preview: img('data/prdimg', 'prdimg_l1') },
    ],
  },

  courses: {
    title: '강좌', list: '#/courses',
    read: { screen: 'courseRead', params: (id) => ({ sn: id }) },
    create: { screen: 'courseForm', params: () => ({ typecode: '' }) },
    object: 'cvo',
    apiResource: 'courses', apiId: (r) => r.sn,
    save: 'courseSave',
    remove: { url: 'csDelHj', confirm: '강좌를 삭제하시겠습니까? 강의/과제 정보에 영향을 줄 수 있습니다.' },
    extra: [{ label: '연결 강의·과제', only: 'edit', route: (r) => `/content/courses?tab=chapters&code2=${q(r.leccode)}` }],
    // the legacy JS copied each checkbox into ck* hidden fields ("on"/"off"); the other ck* were sent empty
    hidden: (r) => ({ sn: r.sn ?? '', cknewsign: '', cksale: '', ckexperi: '' }),
    fields: [
      { name: 'lecname', label: '강좌명', required: true },
      { name: 'info_use', label: '노출(오픈)', type: 'select', placeholder: '::선택::', options: YN('오픈(노출)', '비노출') },
      { name: 'catcode', label: '강좌 분류', type: 'select', placeholder: '::선택::', options: { list: 'selctype', value: 'catcode', label: 'catname' } },
      { name: 'term', label: '수강 기간' },
      {
        name: 'groups', label: '강좌 그룹', type: 'checkboxes',
        items: [
          { name: 'best', text: 'BEST', mirror: 'ckbest' },
          { name: 'popular', text: '인기', mirror: 'ckpopular' },
          { name: 'recom', text: '추천', mirror: 'ckrecom' },
        ],
      },
      { name: 'conprice', label: '원가격', type: 'number' },
      { name: 'sellprice', label: '판매가격', type: 'number', required: true },
      { name: 'info_value5', label: '강좌 소개', type: 'textarea', rows: 4, help: '한글 100자 이내' },
      { name: 'prdcode', label: '연동 교재', type: 'select', placeholder: '::선택::', options: { list: 'sbk', value: 'prdcode', label: 'prdname' } },
      { name: 'teacheridx', label: '강의 방식' },
      { name: 'cosimg1file', label: '배너 이미지 1', type: 'file', accept: 'image/*', help: '500x400 이상, jpg', preview: img('data/lecimg', 'lecimg_r') },
      { name: 'cosimg2file', label: '배너 이미지 2', type: 'file', accept: 'image/*', preview: img('data/lecimg', 'lecimg_l1') },
      { name: 'cosimg3file', label: '배너 이미지 3', type: 'file', accept: 'image/*', preview: img('data/lecimg', 'lecimg_m1') },
      { name: 'cosimg4file', label: '배너 이미지 4', type: 'file', accept: 'image/*', preview: img('data/lecimg', 'lecimg_s1') },
      { name: 'cosimg5file', label: '강좌 소개 빅배너', type: 'file', accept: 'image/*', help: '800x1000 이상', preview: img('data/lecimg', 'lecimg_s5') },
    ],
  },

  surveys: {
    title: '시험지', list: '#/s/surveyList',
    read: { screen: 'surveyRead', params: (id) => ({ idx: id }) },
    create: { screen: 'surveyForm' },
    object: 'survey',
    apiResource: 'tests', apiId: (r) => r.testcode,
    save: 'surveySave',
    saveNew: 'testInsert',
    remove: { url: 'surveyDelete', confirm: '시험 신청 정보, 답안 제출 정보도 함께 삭제됩니다. 삭제하시겠습니까?' },
    hidden: (r) => ({ sn: r.sn ?? '', testcode: r.testcode ?? '' }),
    // legacy fn_formSv: a linked course makes it a 과제 (showset N), otherwise an online 시험 (Y)
    beforeSubmit: (fd) => fd.set('showset', fd.get('prior') ? 'N' : 'Y'),
    fields: [
      { name: 'testname', label: '시험 제목', required: true },
      { name: 'title', label: '서브 타이틀', required: true },
      { name: 'searchkey', label: '분류', type: 'select', placeholder: '::선택::', options: { list: 'usercodeList', value: 'code', label: 'codename' } },
      { name: 'testicon', label: '시험 종류', type: 'select', options: [['DBT', 'DBT']], default: 'DBT' },
      { name: 'prior', label: '연결 강좌', type: 'select', placeholder: '::선택:: (선택 시 재원생 과제)', options: { list: 'courseList', value: 'leccode', label: 'lecname' } },
      { name: 'ordercnt', label: '강좌 내 순서', type: 'number' },
      { name: 'question', label: '문항 수', type: 'number' },
      { name: 'time', label: '시험 시간(분)', type: 'number', required: true },
      { name: 'sellprice', label: '실판매가', type: 'number', required: true },
      { name: 'conprice', label: '노출 판매가', type: 'number' },
      { name: 'mdate', label: '정답 노출 일정', type: 'number', placeholder: 'YYYYMMDD' },
      { name: 'content', label: '주의사항', type: 'textarea', rows: 4 },
      { name: 'cosimg1file', label: '소배너', type: 'file', accept: 'image/*', preview: img('data/prdimg', 'testimg_r') },
      { name: 'cosimg2file', label: '대배너', type: 'file', accept: 'image/*', preview: img('data/prdimg', 'testimg_l1') },
    ],
    extra: [{ label: '시험지 문항', only: 'edit', route: (r) => `/content/exams?tab=pool&svyno=${q(`${r.testcode}_${r.idx}`)}` }],
  },

  classes: {
    title: '클래스(분반)', list: '#/s/bunbanList',
    note: '반 편성(학생·강의 배정, 요일 일정)은 등록 후 기존 상세 화면에서 진행합니다.',
    create: { screen: 'bunbanForm' },
    read: { screen: 'bunbanForm' },
    object: 'bInfo',
    save: 'bunbanSave',
    hidden: () => ({ cu_kind: '고등부', cu_category: '' }),
    fields: [
      { name: 'cu_memo', label: '반 이름', required: true },
      { name: 'cu_explan', label: '대상' },
      { name: 'cu_use_day', label: '기간 시작', type: 'date', required: true },
      { name: 'cu_use_time', label: '기간 종료', type: 'date', required: true },
      { name: 'cu_opt1', label: '강사' },
      { name: 'cu_opt5', label: '비고' },
    ],
  },

  orders: {
    title: '교재 주문', list: '#/s/basketList',
    read: { screen: 'basketOne', params: (id) => ({ sn: id }) },
    object: 'faqinfo',
    save: 'prdsellSave',
    remove: { url: 'prdsellDel', confirm: '주문을 삭제하시겠습니까?' },
    hidden: (r) => ({ sn: r.sn ?? '', idx: r.idx ?? '' }),
    fields: [
      { name: 'orderid', label: '주문번호', type: 'static', value: (r) => r.orderid || r.idx },
      { name: 'buyer', label: '구매자', type: 'static', value: (r) => `${r.send_name ?? ''} (${r.send_id ?? ''})` },
      { name: 'prdname', label: '교재', type: 'static' },
      { name: 'receiver', label: '수령인', type: 'static', value: (r) => [r.rece_name, r.rece_tphone].filter(Boolean).join(' / ') },
      { name: 'rece_address', label: '배송지', type: 'static' },
      { name: 'opttitle7', label: '택배 번호' },
      { name: 'optcode7', label: '택배 배송일자', placeholder: 'YYYY-MM-DD' },
    ],
  },

  students: {
    title: '수강생', list: '#/students',
    layout: 'student-detail',
    read: { screen: 'studentRead', params: (id) => ({ userid: id }) },
    object: 'cvo',
    save: 'studentSave',
    remove: {
      url: 'studentDelete', confirm: '수강생 정보를 삭제하시겠습니까? 시스템에 영향을 줄 수 있습니다.',
      when: (r, data) => Number(data.objects?.leccnt ?? r.cucnt ?? 0) < 1, blocked: '수강 정보가 있어 삭제할 수 없습니다.',
    },
    hidden: (r) => ({ sn: r.sn ?? '', userid: r.userid ?? '', usertypecode: r.usertypecode ?? '' }),
    fields: [
      { name: 'userid', label: '아이디', type: 'static' },
      { name: 'username', label: '회원명', required: true },
      { name: 'mobile', label: '연락처' },
      { name: 'email', label: '이메일' },
      { name: 'job', label: '학부모 휴대폰' },
      { name: 'birthday', label: '출생연도', type: 'select', placeholder: '출생연도 선택', options: () => Array.from({ length: 2015 - 1988 + 1 }, (_, i) => [String(1988 + i), `${1988 + i}년도`]) },
      { name: 'flags', label: '수신 동의', type: 'checkboxes', items: [{ name: 'memo1', text: '동의', mirror: 'memo', on: 'Y', off: 'N', checked: (r) => r.memo === 'Y' }] },
      { name: 'addinfo3', label: '학교' },
      { name: 'addinfo4', label: '학년' },
      { name: 'addinfo5', label: '반' },
      { name: 'post', label: '비고', type: 'textarea', rows: 3 },
    ],
    sections: [
      { title: '기본 정보', fields: ['userid', 'username', 'birthday', 'flags'] },
      { title: '연락 정보', fields: ['mobile', 'email', 'job'] },
      { title: '학적 · 메모', fields: ['addinfo3', 'addinfo4', 'addinfo5', 'post'] },
    ],
    extra: [{ label: '비밀번호 변경(기존)', legacy: (r) => `studentRead?userid=${q(r.userid)}` }],
    grids: (data) => [
      ...studentMyPageTabs(data.objects?.myPage),
      {
        title: '온라인 수강', list: 'suclist',
        columns: [
          { field: 'lecname', headerName: '강좌', flex: 2, minWidth: 200 },
          { field: 'movname', headerName: '강의', flex: 2, minWidth: 200 },
          { field: 'total', headerName: '진도', width: 110, cellClass: ['num', 'ag-right-aligned-cell'], type: 'rightAligned' },
          { field: 'wdate', headerName: '최근 수강일시', minWidth: 160, valueFormatter: (p) => fmt.datetime(p.value) },
        ],
      },
      {
        title: '온라인 응시', list: 'examlist',
        columns: [
          { field: 'testcode', headerName: '시험 코드', minWidth: 160 },
          { field: 'subidx', headerName: '회차', width: 100 },
          { field: 'totalpoint', headerName: '점수', width: 110, cellClass: ['num', 'ag-right-aligned-cell'], type: 'rightAligned' },
        ],
      },
    ],
  },
};

// ── Remaining legacy screens ────────────────────────────────────────────────
const enroll = (kind, title, screen, save, list, valueKey, labelKey, courseLabel) => ({
  title, list,
  note: '수강생을 대신해 신청을 등록합니다. (기존 화면과 같은 처리)',
  create: { screen, params: () => ({ code2: '' }) },
  save,
  saveLabel: '신청 등록',
  fields: [
    { name: 'courseid', label: courseLabel, type: 'select', placeholder: '::선택::', required: true, options: { list: 'courseList', value: valueKey, label: labelKey } },
    { name: 'userid', label: '수강생 아이디', required: true, placeholder: '수강생 관리에서 아이디를 확인하세요' },
  ],
});
Object.assign(FORMS, {
  enroll_course: enroll('course', '과정 신청 대행', 'CosUserForm', 'CosUserSave', '#/s/CosUserList', 'cosn', 'cotitle', '과정'),
  enroll_exam: enroll('exam', '시험 신청 대행', 'ExamUserForm', 'ExamUserSave', '#/s/ExamUserList', 'testcode', 'cotitle', '시험'),
  enroll_book: enroll('book', '교재 신청 대행', 'BookUserForm', 'BookUserSave', '#/s/BookUserList', 'prdcode', 'prdname', '교재'),

  posts: {
    title: '게시물', list: (qs) => `#/s/bbsList`,
    read: { screen: 'bbsRead', params: (id, qs) => ({ sn: id, code2: qs.code2 || '' }) },
    create: { screen: 'bbsForm', params: (id, qs) => ({ code2: qs.code2 || '' }) },
    object: 'bbs',
    save: 'bbsSave',
    saveNew: 'bbsSave2',
    remove: { url: 'bbsDelete2', confirm: '게시물을 삭제하시겠습니까?' },
    hidden: (r, qs, isNew, data) => ({ idx: r.idx ?? '', sn: r.idx ?? '', code: r.code || data.objects?.code || qs.code2 || '' }),
    note: (r, data) => `게시판: ${r.catname || data.objects?.code || ''}`,
    fields: [
      { name: 'subject', label: '제목', required: true },
      { name: 'category', label: '요약', type: 'textarea', rows: 2, help: '목록·메인에 표시되는 짧은 요약(선택)' },
      { name: 'content', label: '내용', type: 'richtext', height: 200 },
      { name: 'img1file', label: '첨부파일', type: 'file', preview: (r) => r.upfile5 && `/admin/${q(r.upfile5)}` },
    ],
  },

  questions: {
    title: '서술형 문항', list: '#/s/khqslist',
    read: { screen: 'khqsread', params: (id) => ({ sn: id }) },
    create: { screen: 'khqsform' },
    object: 'khqsvo',
    save: 'khqsupdate',
    saveNew: 'khqssave',
    remove: { url: 'khqsdelete', confirm: '문항을 삭제하면 관련 시험 구성과 응시 기록도 삭제됩니다. 삭제하시겠습니까?' },
    hidden: (r, qs, isNew, data) => ({ sn: r.sn ?? '', quuid: r.quuid || data.objects?.quuid || (isNew ? crypto.randomUUID().replace(/-/g, '').slice(0, 20) : '') }),
    fields: [
      { name: 'title', label: '제목', required: true },
      { name: 'leccode', label: '분류', type: 'select', placeholder: '::선택::', options: { list: 'leccodeList', value: 'code', label: 'codename' } },
      { name: 'qstype', label: '타입', type: 'select', required: true, placeholder: '::선택::', options: [['Q1', 'Q1: 단일선택'], ['Q2', 'Q2: 단답형'], ['Q3', 'Q3: 단답 유사답안'], ['Q5', 'Q5: OX'], ['Q6', 'Q6: 지문 선택'], ['Q7', 'Q7: Drag 지문'], ['Q8', 'Q8: Drag 문장'], ['Q10', 'Q10: Click 지문'], ['Q11', 'Q11: Click 문장']] },
      { name: 'keywrd', label: '키워드' },
      { name: 'qsbi', label: '비중', type: 'select', options: Array.from({ length: 9 }, (_, i) => [String(i + 1), String(i + 1)]), default: '5' },
      { name: 'qsdi', label: '난이도', type: 'select', options: Array.from({ length: 9 }, (_, i) => [String(i + 1), String(i + 1)]), default: '5' },
      { name: 'qsri', label: '종류(Radar)', type: 'select', options: ['문법', '독해', '어휘', '리스닝', '작문'].map((x) => [x, x]) },
      { name: 'qstsubject_h', label: '문항(지문)', type: 'richtext', source: 'qstsubject', height: 260 },
      { name: 'qstsubject2', label: '지문 2', type: 'textarea', rows: 3 },
      { name: 'qstword', label: '단어/문장 1', type: 'textarea', rows: 2 },
      { name: 'qstword2', label: '단어/문장 2', type: 'textarea', rows: 2 },
      { name: 'answord', label: '답안', type: 'multitext', count: 'anscnt', placeholder: 'Q1: 정답 번호 / 그 외: 정답(유사답안은 여러 줄)', items: (r, lists) => (lists.listAns || []).map((a) => a.answord) },
      { name: 'qmemo', label: '해설', type: 'textarea', rows: 4 },
    ],
  },

  qstn: {
    title: '시험지 문항', list: '#/s/surveypoolList',
    read: { screen: 'qstnRead', params: (id, qs) => ({ idx: id, svyno: qs.svyno || '' }) },
    object: 'surveypool',
    save: 'qstnSaveHjj',
    remove: { url: 'qstnDel', confirm: '문항 삭제로 응시자 성적 및 전체 시험지 구성에 오류가 발생할 수 있습니다. 삭제하시겠습니까?' },
    hidden: (r, qs, isNew, data) => ({ idx: r.idx ?? '', testcode: data.objects?.testcode ?? '', subidx: data.objects?.subidx ?? '', svyno: qs.svyno || '' }),
    note: (r, data) => `시험코드-서브번호: ${data.objects?.testcode ?? ''}_${data.objects?.subidx ?? ''}`,
    fields: [
      { name: 'qnum', label: '순서', type: 'number' },
      { name: 'qtype', label: '문항 속성(Radar)', type: 'select', placeholder: '::선택::', options: { list: 'code2List', value: 'code', label: 'codename' } },
      { name: 'answer', label: '정답 번호' },
      { name: 'titlefile', label: '문항 이미지', type: 'file', accept: 'image/*', preview: (r) => r.title && `/admin/data/testimg/${q(r.title)}`, help: '문항/해설 이미지는 함께 수정해야 합니다.' },
      { name: 'imgfile', label: '해설 이미지', type: 'file', accept: 'image/*', preview: (r) => r.upfile_name && `/admin/data/testimg/${q(r.upfile_name)}` },
    ],
  },

  excelStudents: {
    title: '재원생 엑셀 업로드', list: '#/students',
    note: '엑셀 파일(모든 셀은 텍스트 형식). 아이디는 중복될 수 없으며, 중복이 있으면 전체가 저장되지 않습니다. 열 순서: 아이디/비번/이름/본인휴대폰/이메일/출생년도/보호자휴대폰/학교/학년/반',
    create: { screen: 'excelbookupload' },
    save: 'ExSave', saveLabel: '업로드',
    after: () => '#/students',
    fields: [{ name: 'upexfile', label: '엑셀 파일', type: 'file', accept: '.xls,.xlsx', required: true }],
  },
  excelQuestions: {
    title: '문항 엑셀 업로드', list: '#/s/khqslist',
    note: 'Q1(단일선택) 문항 엑셀 파일(모든 셀은 텍스트 형식). 열 순서: 문항명/지문/해설/정답/보기1/보기2/보기3/보기4/보기5',
    create: { screen: 'exceltup' },
    save: 'ExSave2', saveLabel: '업로드',
    after: () => '#/s/khqslist',
    fields: [{ name: 'upexfile', label: '엑셀 파일', type: 'file', accept: '.xls,.xlsx', required: true }],
  },
});
// students: password change (legacy UserPwEncUpdate stores md5 for the student site)
FORMS.students.extra = [{
  label: '비밀번호 변경', prompt: { title: '수강생 비밀번호 변경', fields: [{ name: 'userpw', label: '새 비밀번호', type: 'password', required: true }], submitLabel: '변경' },
  url: 'UserPwEncUpdate', payload: (r, v) => ({ userid: r.userid, username: r.username, mobile: r.mobile, userpw: v.userpw }), success: '비밀번호를 변경했습니다.',
}];
