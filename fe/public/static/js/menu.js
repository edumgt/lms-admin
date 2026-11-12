// V1 academy workflow first; legacy online commerce and site tools follow.
// `route` = migrated SPA screen, `legacy` = JSP screen opened through the JWT -> session bridge.

export const MENU = [
  {
    id: 'basic', label: '운영 현황',
    items: [
      { label: '대시보드', route: '/dashboard' },
      { label: '일정 관리', route: '/calendar' },
    ],
  },
  {
    id: 'admission', label: '상담·입학',
    items: [
      { label: '상담·테스트 접수', route: '/intakes' },
      { label: '레벨테스트 응시·채점', route: '/level-tests' },
      { label: '진단서·반 배정', route: '/diagnoses' },
    ],
  },
  {
    id: 'learning', label: '재원생·반 운영',
    items: [
      { label: '학생 관리 (LMS)', route: '/lms-students' },
      { label: '반·수업 운영', route: '/classes' },
      { label: '출석부·출결 입력', route: '/attendance' },
    ],
  },
  {
    id: 'homework', label: '숙제·오답 피드백',
    items: [
      { label: '숙제 생성·배포', route: '/homework' },
      { label: '제출·오답 검토', route: '/homework-review' },
    ],
  },
  {
    id: 'family', label: '학부모 소통',
    items: [
      { label: '리포트 생성·승인·발송', route: '/reports' },
      { label: '보호자 관리', route: '/s/etcgoList' },
    ],
  },
  {
    id: 'ai', label: 'AI·룰 운영',
    items: [
      { label: '진단 룰·프롬프트', route: '/rules' },
      { label: 'AI 작업·오류 이력', route: '/ai-jobs' },
    ],
  },
  {
    id: 'stat', label: '통계·집계',
    items: [
      { label: '월별 추이', route: '/stats/monthly' },
      { label: '강좌별 수강인원', route: '/stats/courses' },
      { label: '시험별 응시인원', route: '/stats/exams' },
    ],
  },
  {
    id: 'member', label: '온라인 회원·권한',
    items: [
      { label: '온라인 수강회원', route: '/students' },
      { label: '관리자 계정', route: '/s/staffList' },
      { label: '권한 관리', route: '/permissions' },
      { label: 'LMS 역할 관리', route: '/roles' },
    ],
  },
  {
    id: 'course', label: '온라인 콘텐츠',
    items: [
      { label: '강좌·강의', route: '/content/courses' },
      { label: '시험·문항', route: '/content/exams' },
      { label: '교재·자료', route: '/content/resources' },
    ],
  },
  {
    id: 'payment', label: '결제·주문',
    items: [
      { label: '강좌 결제내역', route: '/s/CosUserList' },
      { label: '시험 결제내역', route: '/s/ExamUserList' },
      { label: '교재 결제내역', route: '/s/BookUserList' },
      { label: '취소내역', route: '/s/CosExUserList' },
      { label: '교재 주문', route: '/s/basketList' },
    ],
  },
  {
    id: 'ops', label: '운영 설정·사이트',
    items: [
      { label: '코드 관리', route: '/s/usercodeList' },
      { label: '재원생 엑셀업로드', route: '/tools/excel-students' },
      { label: '기존 클래스(분반)', route: '/s/bunbanList' },
      { label: '홈페이지 배너', route: '/s/slbannerList' },
      { label: '게시물', route: '/s/bbsList' },
      { label: '수강후기', route: '/s/StudyPList' },
    ],
  },
];

/** The group that owns a SPA route (used to keep that group expanded). */
export function groupOfRoute(route) {
  return MENU.find((g) => g.items.some((i) => i.route === route)) || null;
}
