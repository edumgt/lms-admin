// List screens served through the BE adapter GET /api/screens/{screen} (legacy controllers -> JSON).
// Each entry describes the filters, AG Grid columns and the legacy detail/form screens a row or button opens.
import { fmt } from './dom.js';
import { flagCol, thumbnailCol } from './grid.js';

const q = (v) => encodeURIComponent(v ?? '');
const text = (field, headerName, extra = {}) => ({ field, headerName, ...extra });
const date = (field, headerName) => ({ field, headerName, minWidth: 120, valueFormatter: (p) => fmt.date(p.value) });
const won = (field, headerName) => ({
  field, headerName, minWidth: 110, type: 'rightAligned', cellClass: ['num', 'ag-right-aligned-cell'],
  valueFormatter: (p) => (p.value == null || p.value === '' ? '' : fmt.won(p.value)),
});
const num = (field, headerName) => ({ field, headerName, minWidth: 90, type: 'rightAligned', cellClass: ['num', 'ag-right-aligned-cell'] });
const combo = (headerName, fn, extra = {}) => ({ headerName, valueGetter: (p) => (p.data ? fn(p.data) : ''), ...extra });
const nameWithId = (name, id) => (r) => (r[name] ? `${r[name]} (${r[id] ?? ''})` : r[id] ?? '');
const link = (col) => ({ ...col, cellClass: 'cell-link' });

const fromList = (list, value, label) => ({ list, value, label });

export const SCREENS = {
  usercodeList: {
    title: '코드 관리', group: 'basic',
    listKey: 'listView',
    filters: [{ name: 'code1', label: '대분류', type: 'select', options: fromList('code2List', 'code1', 'code1'), all: '전체' }],
    columns: [link(text('code', '코드')), text('codename', '코드명', { flex: 2 }), text('code1', '대분류'), text('code2', '중분류'), text('code3', '소분류')],
    open: (r, f) => ({ route: `/codes/${r.id}?code2=${q(f.code2)}` }),
    actions: [{ label: '신규 코드', route: '/codes/new', primary: true }],
  },
  etcgoList: {
    title: '보호자 관리', group: 'member',
    listKey: 'listview',
    filters: [{ name: 'elsname', label: '보호자명', type: 'text' }],
    columns: [link(text('elsname', '보호자 명')), text('phone', '보호자 폰번호'), num('gocnt', '대상인원(명)')],
    open: (r) => ({ route: `/guardians/${r.sn}` }),
    actions: [{ label: '신규 보호자', route: '/guardians/new', primary: true }],
  },
  staffList: {
    title: '관리자 관리', group: 'member',
    listKey: 'listview',
    filters: [],
    columns: [link(text('userid', '아이디')), text('username', '이름'), text('codename', '분류'), text('mobile', '연락처')],
    open: (r) => ({ route: `/staff/${q(r.userid)}` }),
    actions: [{ label: '신규 관리자', route: '/staff/new', primary: true }],
  },
  chapterList: {
    title: '강의/과제 관리', group: 'course',
    listKey: 'chapterList',
    filters: [{ name: 'code2', label: '강좌', type: 'select', options: fromList('courseList', 'leccode', 'lecname'), required: true }],
    columns: [
      combo('종류', (r) => ({ URL: '동영상강의', FILE: '과제' }[r.cotitle] || r.cotitle || ''), { minWidth: 110 }),
      link(text('chaptitle', '이름', { flex: 2, minWidth: 220 })), num('runtime', '러닝타임(분)'), text('prv', '맛보기'),
      text('mp4url', 'Youtube URL', { minWidth: 180 }), text('upfile_name', '첨부파일', { minWidth: 160 }),
    ],
    open: (r, f) => ({ route: `/chapters/${r.sn}?code2=${q(f.code2)}` }),
    actions: [{ label: '신규 강의', route: (f) => `/chapters/new?code2=${q(f.code2)}`, primary: true }],
  },
  worklist: {
    title: '첨삭과제 관리', group: 'course',
    listKey: 'listview',
    filters: [
      { name: 'code2', label: '과정', type: 'select', options: fromList('courseList2', 'cosn', 'cotitle'), all: '전체', allValue: '0' },
      { name: 'userid', label: '아이디', type: 'text' },
      { name: 'title', label: '과제제목', type: 'text' },
      { name: 'wdate1', label: '제출일 from', type: 'date' },
      { name: 'wdate2', label: 'to', type: 'date' },
    ],
    columns: [
      combo('학생명(아이디)', nameWithId('username', 'userid'), { minWidth: 170 }), text('title', '과제제목', { flex: 2, minWidth: 200 }),
      text('workfile', '과제파일', { minWidth: 150 }), text('stfile', '제출파일', { minWidth: 150 }), date('wdate', '제출일자'),
      text('advice', '강사평가', { minWidth: 160 }),
    ],
    rowActions: [{
      label: '평가', style: 'primary', title: (r) => `첨삭 평가 · ${r.username ?? ''} (${r.userid})`,
      fields: [{ name: 'title', label: '평가 제목', required: true, value: (r) => r.advice ? '' : '' }, { name: 'post', label: '평가 내용', type: 'textarea', required: true }],
      url: 'updateWorkTT', payload: (r, f, v) => ({ userid: r.userid, memo1: r.idx, title: v.title, post: v.post }),
    }],
  },
  CosUserList: {
    title: '강좌결제내역', group: 'payment',
    listKey: 'courseserList',
    filters: [
      { name: 'code2', label: '과정', type: 'select', options: fromList('courseList', 'cosn', 'cotitle'), all: '전체' },
      { name: 'username', label: '수강생명', type: 'text' },
      { name: 'userid', label: '수강생아이디', type: 'text' },
    ],
    columns: [combo('수강생', nameWithId('username', 'userid'), { minWidth: 200 }), text('title', '강좌명', { flex: 2, minWidth: 200 }), won('price', '구매가'), date('wdate', '신청일자')],
    rowActions: [{
      label: '취소처리', style: 'danger', title: (r) => `수강 취소 · ${r.username ?? ''} (${r.userid})`,
      fields: [{ name: 'refund', label: '환불금액', type: 'number', required: true, value: (r) => r.price }, { name: 'reason', label: '취소사유', type: 'textarea', required: true }],
      url: 'deleteCosUser', payload: (r, f, v) => ({ userid: r.userid, courseid: r.courseid || f.code2 || '', refund: v.refund, reason: v.reason }),
    }],
    actions: [{ label: '과정신청대행', route: '/enroll/course', primary: true }],
  },
  ExamUserList: {
    title: '시험결제내역', group: 'payment',
    listKey: 'courseserList',
    filters: [
      { name: 'code2', label: '시험', type: 'select', options: fromList('courseList', 'testcode', 'cotitle'), all: '전체' },
      { name: 'username', label: '수강생명', type: 'text' },
      { name: 'userid', label: '수강생아이디', type: 'text' },
    ],
    columns: [combo('수강생', nameWithId('username', 'userid'), { minWidth: 200 }), text('title', '시험명', { flex: 2, minWidth: 200 }), won('price', '구매가'), date('wdate', '신청일자')],
    rowActions: [{
      label: '취소처리', style: 'danger', title: (r) => `시험 취소 · ${r.username ?? ''} (${r.userid})`,
      fields: [{ name: 'refund', label: '환불금액', type: 'number', required: true, value: (r) => r.price }, { name: 'reason', label: '취소사유', type: 'textarea', required: true }],
      url: 'deleteExamUser', payload: (r, f, v) => ({ userid: r.userid, courseid: r.courseid || f.code2 || '', refund: v.refund, reason: v.reason }),
    }],
    actions: [{ label: '시험신청대행', route: '/enroll/exam', primary: true }],
  },
  BookUserList: {
    title: '교재결제내역', group: 'payment',
    listKey: 'courseserList',
    filters: [
      { name: 'code2', label: '교재', type: 'select', options: fromList('courseList', 'prdcode', 'prdname'), all: '전체' },
      { name: 'username', label: '수강생명', type: 'text' },
      { name: 'userid', label: '수강생아이디', type: 'text' },
    ],
    columns: [combo('수강생', nameWithId('username', 'userid'), { minWidth: 200 }), text('title', '교재명', { flex: 2, minWidth: 200 }), won('price', '구매가'), date('wdate', '신청일자')],
    rowActions: [{
      label: '취소처리', style: 'danger', title: (r) => `교재 취소 · ${r.username ?? ''} (${r.userid})`,
      fields: [{ name: 'refund', label: '환불금액', type: 'number', required: true, value: (r) => r.price }, { name: 'reason', label: '취소사유', type: 'textarea', required: true }],
      url: 'deleteBookUser', payload: (r, f, v) => ({ userid: r.userid, courseid: r.courseid || f.code2 || '', refund: v.refund, reason: v.reason }),
    }],
    actions: [{ label: '교재신청대행', route: '/enroll/book', primary: true }],
  },
  CosExUserList: {
    title: '취소내역', group: 'payment',
    listKey: 'courseserList',
    filters: [],
    columns: [
      text('userid', '수강생', { minWidth: 160 }),
      combo('종류', (r) => (r.testname ? `강좌: ${r.testname}` : r.lecname ? `시험: ${r.lecname}` : ''), { flex: 2, minWidth: 220 }),
      won('price', '환불금액'), date('wdate', '취소일자'),
    ],
  },
  khqslist: {
    title: '서술형 문항관리', group: 'exam',
    listKey: 'listview',
    filters: [
      {
        name: 'qstype', label: '문항종류', type: 'select', all: '전체',
        options: [['Q1', 'Q1: 단일선택'], ['Q2', 'Q2: 단답형'], ['Q3', 'Q3: 단답 유사답안'], ['Q5', 'Q5: OX'], ['Q6', 'Q6: 지문 선택'],
          ['Q7', 'Q7: Drag 지문'], ['Q8', 'Q8: Drag 문장'], ['Q10', 'Q10: Click 지문'], ['Q11', 'Q11: Click 문장']],
      },
      { name: 'searchKeyword', label: '검색어', type: 'text', placeholder: '제목 또는 키워드' },
    ],
    columns: [text('lecname', '과목', { minWidth: 140 }), link(text('title', '문항 제목', { flex: 3, minWidth: 260 })), text('qstype', '타입'), text('qsri', '분류')],
    open: (r) => ({ route: `/questions/${r.sn}` }),
    actions: [{ label: '신규 문항', route: '/questions/new', primary: true }],
  },
  surveyList: {
    title: '시험지 관리', group: 'exam',
    listKey: 'surveyList',
    filters: [
      { name: 'showset', label: '종류', type: 'select', options: [['Y', '온라인 시험'], ['N', '재원생 과제']], all: '전체' },
      { name: 'testname', label: '시험명', type: 'text' },
    ],
    columns: [
      text('lectpname', '분류'), combo('과제/시험', (r) => (r.showset === 'N' ? '과제' : '시험')), text('mdate', '정답공개일', { minWidth: 110 }),
      link(text('title', '시험지명', { flex: 2, minWidth: 200 })), text('testname', '부제목', { flex: 2, minWidth: 200 }), num('svcnt', '실문항수'),
    ],
    open: (r) => ({ route: `/surveys/${r.idx}` }),
    actions: [{ label: '신규 시험지', route: '/surveys/new', primary: true }],
  },
  surveypoolList: {
    title: '시험지별 문항관리', group: 'exam',
    note: '시험지를 선택해 구성 문항과 정답을 확인합니다. 원본 문항은 서술형 문항 탭에서 수정할 수 있습니다.',
    listKey: 'listview',
    filters: [{
      name: 'svyno', label: '시험지', type: 'select', required: true,
      options: { list: 'surveyList', value: (o) => `${o.testcode}_${o.idx}`, label: (o) => `${o.title} / ${o.testname}` },
    }],
    columns: [text('qtype', '문항속성코드'), text('qtypename', '문항속성분류'), link(text('title', '문항', { flex: 2, minWidth: 220 })), text('answer', '정답')],
    // Test composition rows can originate from either the legacy wiz_question
    // table or the current khqstn composition.  Show a safe read-only popup;
    // question editing remains available from 서술형 문항관리.
  },
  selectVwResponse: {
    title: '응시결과 관리', group: 'exam',
    listKey: 'splist',
    filters: [],
    columns: [text('title', '분류', { minWidth: 160 }), link(text('testname', '시험지명', { flex: 2, minWidth: 240 })), num('rescnt', '응시수')],
    open: (r) => ({ route: `/exam-results?testcode=${q(r.testcode)}&idx=${q(r.idx)}&testicon=${q(r.testicon)}` }),
  },
  productList: {
    title: '교재관리', group: 'book',
    listKey: 'listview',
    rowHeight: 64,
    filters: [
      { name: 'catcode', label: '분류', type: 'select', options: fromList('catlist', 'catcode', 'catname'), all: '전체' },
      { name: 'prdname', label: '교재명', type: 'text' },
    ],
    columns: [
      thumbnailCol({ headerName: '표지', shape: 'cover', src: (r) => r.prdimg_r && `/admin/data/prdimg/${encodeURIComponent(r.prdimg_r)}`, alt: (r) => r.prdname }),
      link(text('prdname', '교재명', { flex: 2, minWidth: 240 })), won('sellprice', '가격'),
      flagCol('pirnt', '프린트물', { onLabel: '프린트', offLabel: '-' }), flagCol('showset', '노출'),
    ],
    open: (r) => ({ route: `/products/${r.prdcode}` }),
    actions: [{ label: '신규 교재', route: '/products/new', primary: true }],
  },
  basketList: {
    title: '주문관리', group: 'book',
    listKey: 'listview',
    filters: [
      { name: 'send_id', label: '구매아이디', type: 'text' },
      { name: 'send_name', label: '구매자명', type: 'text' },
      { name: 'prdname', label: '교재명', type: 'text' },
    ],
    columns: [
      link(text('idx', '주문번호')), combo('구매아이디(이름)', nameWithId('send_name', 'send_id'), { minWidth: 180 }),
      combo('교재명(교재코드)', (r) => `${r.prdname ?? ''} (${r.prdcode ?? ''})`, { flex: 2, minWidth: 220 }),
      won('prdprice', '구매가격'), date('wdate', '주문일자'), date('deliver_date', '배송(다운)일자'),
    ],
    open: (r) => ({ route: `/orders/${encodeURIComponent(r.idx)}` }),
  },
  bbsList: {
    title: '게시물 관리', group: 'ops',
    listKey: 'listview',
    filters: [
      { name: 'code2', label: '게시판', type: 'select', options: fromList('code2List', 'code', 'catname'), required: true },
      { name: 'title', label: '제목', type: 'text' },
      { name: 'userid', label: '작성자', type: 'text' },
      { name: 'wdate1', label: '작성일 from', type: 'date' },
      { name: 'wdate2', label: 'to', type: 'date' },
    ],
    columns: [link(text('subject', '제목', { flex: 3, minWidth: 260 })), date('wdate', '날짜'), text('memid', '작성인'), text('catname', '분류')],
    open: (r, f) => ({ route: `/posts/${r.idx}?code2=${q(f.code2)}` }),
    actions: [{ label: '새 글', route: (f) => `/posts/new?code2=${q(f.code2)}`, primary: true }],
  },
  StudyPList: {
    title: '수강후기관리', group: 'ops',
    listKey: 'listview',
    filters: [
      { name: 'code2', label: '강좌', type: 'select', options: fromList('courseList', 'cosn', 'cotitle'), all: '전체' },
      { name: 'wdate1', label: '작성일 from', type: 'date' },
      { name: 'wdate2', label: 'to', type: 'date' },
    ],
    columns: [
      combo('작성자', nameWithId('name', 'memid'), { minWidth: 170 }), num('star', '하트수'), text('content', '내용', { flex: 3, minWidth: 260, tooltipField: 'content' }),
      date('wdate', '날짜'), combo('메인노출', (r) => (String(r.recom) === '1' ? '메인노출 중' : '-')),
    ],
    rowActions: [{
      label: (r) => (String(r.recom) === '1' ? '메인노출 해제' : '메인노출'), style: 'neutral',
      confirm: (r) => (String(r.recom) === '1' ? '메인 노출을 해제할까요?' : '메인에 노출할까요?'),
      url: 'postUpMain', payload: (r) => ({ sn: r.idx, type: r.recom ?? '0' }),
    }],
  },
  bunbanList: {
    title: '클래스(분반)관리', group: 'biz',
    listKey: 'listview',
    filters: [{ name: 'searchKeyword', label: '검색어', type: 'text' }],
    columns: [
      link(text('cu_memo', '반명', { flex: 2, minWidth: 180 })), text('cu_number', '반번호'),
      combo('운영기간', (r) => `${r.cu_use_day ?? ''} ~ ${r.cu_use_time ?? ''}`, { minWidth: 200 }), text('cu_opt1', '강사'), text('cu_explan', '대상', { minWidth: 160 }),
    ],
    open: (r) => ({ route: `/classes/${r.cu_no}` }),
    actions: [{ label: '신규 클래스', route: '/classes/new', primary: true }],
  },
  slbannerList: {
    title: '홈피 배너관리', group: 'biz',
    listKey: 'listview',
    filters: [],
    columns: [link(text('title', '대문구', { flex: 2, minWidth: 200 })), text('subtitle', '소문구', { flex: 2, minWidth: 200 }), text('info', '링크주소', { minWidth: 180 }), text('img1', '이미지', { minWidth: 160 })],
    open: (r) => ({ route: `/banners/${r.sn}` }),
    actions: [{ label: '신규 배너', route: '/banners/new', primary: true }],
  },
};
