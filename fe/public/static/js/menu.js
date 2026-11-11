// Sidebar menu - same groups/order as the legacy common/menu.jsp.
// `route` = migrated SPA screen, `legacy` = JSP screen opened through the JWT -> session bridge.

export const MENU = [
  {
    id: 'basic', label: '기본정보관리',
    items: [
      { label: '대시보드', route: '/dashboard' },
      { label: '코드 관리', route: '/s/usercodeList' },
      { label: '재원생 엑셀업로드', route: '/tools/excel-students' },
      { label: '문항 엑셀업로드', route: '/tools/excel-questions' },
    ],
  },
  {
    id: 'member', label: '회원관리',
    items: [
      { label: '수강생 관리', route: '/students' },
      { label: '보호자 관리', route: '/s/etcgoList' },
      { label: '관리자 관리', route: '/s/staffList' },
      { label: '권한 관리', route: '/permissions' },
      { label: 'LMS 역할 관리', route: '/roles' },
    ],
  },
  {
    id: 'course', label: '강좌관리',
    items: [
      { label: '강좌정보관리', route: '/courses' },
      { label: '강의/과제 관리', route: '/s/chapterList' },
      { label: '첨삭과제 관리', route: '/s/worklist' },
      { label: 'PDF,HWP 관리', route: '/tools/hwp' },
    ],
  },
  {
    id: 'payment', label: '결제관리',
    items: [
      { label: '강좌결제내역', route: '/s/CosUserList' },
      { label: '시험결제내역', route: '/s/ExamUserList' },
      { label: '교재결제내역', route: '/s/BookUserList' },
      { label: '취소내역', route: '/s/CosExUserList' },
    ],
  },
  {
    id: 'exam', label: '시험관리',
    items: [
      { label: '서술형 문항관리', route: '/s/khqslist' },
      { label: '시험지 관리', route: '/s/surveyList' },
      { label: '시험지별 문항관리', route: '/s/surveypoolList' },
      { label: '응시결과 관리', route: '/s/selectVwResponse' },
    ],
  },
  {
    id: 'book', label: '교재 관리',
    items: [
      { label: '교재관리', route: '/s/productList' },
      { label: '주문관리', route: '/s/basketList' },
    ],
  },
  {
    id: 'admission', label: '상담·진단',
    items: [
      { label: '접수 관리', route: '/intakes' },
      { label: '레벨테스트 응시', route: '/level-tests' },
      { label: '진단서 · 반 배정', route: '/diagnoses' },
    ],
  },
  {
    id: 'learning', label: '학습운영',
    items: [
      { label: '학생 관리 (LMS)', route: '/lms-students' },
      { label: '반 운영', route: '/classes' },
      { label: '출석부', route: '/attendance' },
      { label: '숙제 · 오답 피드백', route: '/homework' },
      { label: '학부모 리포트', route: '/reports' },
    ],
  },
  {
    id: 'ops', label: '운영도구',
    items: [
      { label: '룰 · 프롬프트', route: '/rules' },
      { label: 'AI 작업 큐', route: '/ai-jobs' },
      { label: '일정 관리', route: '/calendar' },
      { label: '게시물 관리', route: '/s/bbsList' },
      { label: '수강후기관리', route: '/s/StudyPList' },
    ],
  },
  {
    id: 'biz', label: '사업관리',
    items: [
      { label: '클래스(분반)관리', route: '/s/bunbanList' },
      { label: '홈피 배너관리', route: '/s/slbannerList' },
    ],
  },
  {
    id: 'stat', label: '통/집계',
    items: [
      { label: '추이', route: '/stats/monthly' },
      { label: '강좌별 수강인원', route: '/stats/courses' },
      { label: '시험별 응시인원', route: '/stats/exams' },
    ],
  },
];

/** The group that owns a SPA route (used to keep that group expanded). */
export function groupOfRoute(route) {
  return MENU.find((g) => g.items.some((i) => i.route === route)) || null;
}
