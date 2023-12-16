package com.ultarischool.course;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CourseSvc {
	@Autowired
	private SqlSessionTemplate sqlSession;

	/* 수강 취소 정보 카운팅 */
	public Integer countAllExCourseUser(CourseExample example) {
		return sqlSession.selectOne("countAllExCourseUser", example);
	}

	/* 수강 취소 */
	public void deleteCosUser(CourseVO param) {
		sqlSession.delete("deleteCosUser", param);
	}

	/* 시험 취소 */
	public void deleteExamUser(CourseVO param) {
		sqlSession.delete("deleteExamUser", param);
	}
	
	/* 교재 취소 */
	public void deleteBookUser(CourseVO param) {
		sqlSession.delete("deleteBookUser", param);
	}

	/* 수강 취소 정보 별도 테이블로 저장 */
	public void insExCosuser(CourseVO param) {
		sqlSession.insert("insExCosuser", param);
	}

	/* 시험 취소 정보 별도 테이블로 저장 */
	public void insExCosuser2(CourseVO param) {
		sqlSession.insert("insExCosuser2", param);
	}
	
	

	/* 강좌 상세 */
	public CourseVO selCourseOne(Integer sn) {
		return sqlSession.selectOne("selCourseOneHong", sn);
	}

	/* 홍지문 패키지 상세 */
	public CourseVO selPackTitle(Integer param) {
		return sqlSession.selectOne("selPackageOne", param);
	}

	/* 홍지문 패키지 목록 */
	public List<CourseVO> selectAllPackage(CourseExample example) {
		return sqlSession.selectList("selectAllPackage", example);
	}

	/* Select Box 용 패키지 목록 */
	public List<CourseVO> selListPkg() {
		return sqlSession.selectList("selListPkg");
	}

	/* 강좌 수강 신청자 목록 */
	public List<CourseVO> selectAllCourseUser(CourseExample example) {
		return sqlSession.selectList("selectAllCourseUser", example);
	}

	/* 시험 신청자 목록 */
	public List<CourseVO> selectAllExamUser(CourseExample example) {
		return sqlSession.selectList("selectAllExamUser", example);
	}
	
	/* 교재 신청자 목록 */
	public List<CourseVO> selectAllBookUser(CourseExample example) {
		return sqlSession.selectList("selectAllBookUser", example);
	}

	/* 강좌,시험 취소자 목록 */
	public List<CourseVO> selectAllExCourseUser(CourseExample example) {
		return sqlSession.selectList("selectAllExCourseUser", example);
	}

	/* 강좌 목록 */
	public List<CourseVO> selectAllCourseHtt(CourseExample example) {
		return sqlSession.selectList("selectAllCourseHtt", example);
	}

	/* 강좌 목록 리스트 카운트 */
	public Integer countAllCourseHtt(CourseExample example) {
		return sqlSession.selectOne("countAllCourseHtt", example);
	}

	/* 강좌분류 셀렉박스 */
	public List<CourseVO> selCodeType() {
		return sqlSession.selectList("selCodeType");
	}

	/* 강사목록 */
	public List<CourseVO> selctt() {
		return sqlSession.selectList("selctt");
	}

	/* 동영상 수강 목록 홍지문 2배 이상 수강시간 제한을 위한 목록 */
	public Integer countAllRateUser(CourseExample example) {
		return sqlSession.selectOne("countAllRateUser", example);
	}

	/* 강좌정보 수정 */
	public void updateCourse(CourseVO param) {
		sqlSession.update("updateCourse", param);
	}

	/* 강좌내 강사 목록 sel */
	public List<CourseVO> selCTT110() {
		return sqlSession.selectList("slTTList");
	}

	/* 강좌내 교재 목록 sel */
	public List<CourseVO> selBK() {
		return sqlSession.selectList("slBBList");
	}

	/* 강좌 생성 */
	public void insertCourse(CourseVO param) {
		sqlSession.insert("insertCourse", param);
	}

	/* 강좌 삭제 */
	public void delCourse(String sn) {
		sqlSession.insert("delCourse", sn);
	}

	public List<CourseVO> selTGCode() {
		return sqlSession.selectList("selTGCode");
	}

	public List<CourseVO> selTaG() {
		return sqlSession.selectList("selTaG");
	}

	public List<CourseVO> selETC() {
		return sqlSession.selectList("selETC");
	}

	/* 회원 목록 중 클래스 목록 */
	public List<CourseVO> selBBB() {
		return sqlSession.selectList("selBBB");
	}

	/* 회원 상세 중 클래스 목록 */
	public List<CourseVO> selBBBinfo(String uid) {
		return sqlSession.selectList("selBBBinfo", uid);
	}

	public List<CourseVO> selectAllCourse(CourseExample example) {
		return sqlSession.selectList("selectAllCourse", example);
	}

	public List<CourseVO> selectAllCourseForPck() {
		return sqlSession.selectList("selectAllCourseForPck");
	}

	public Integer countAllCourse(CourseExample example) {
		return sqlSession.selectOne("countAllCourse", example);
	}

	public List<CourseVO> selectAllCoursePkg(CourseExample example) {
		return sqlSession.selectList("selectAllCoursePkg", example);
	}

	public Integer countAllCoursePkg(CourseExample example) {
		return sqlSession.selectOne("countAllCoursePkg", example);
	}

	public Integer countAllPackage(CourseExample example) {
		return sqlSession.selectOne("countAllPackage", example);
	}

	public Integer selMxCsn() {
		return sqlSession.selectOne("selMxCsn");
	}

	public CourseVO selPckCsOne(Integer sn) {
		return sqlSession.selectOne("selPckCsOne", sn);
	}

	public Integer delPckCsOne(Integer sn) {
		return sqlSession.delete("delPckCsOne", sn);
	}

	public CourseVO selPackageOne(Integer sn) {
		return sqlSession.selectOne("selPackageOne", sn);
	}

	public List<CourseVO> selectAllSuryoUser(CourseExample example) {
		return sqlSession.selectList("selectAllSuryoUser", example);
	}

	/* 강의 신청자 */
	public List<CourseVO> selectAllCourseUser2() {
		return sqlSession.selectList("selectAllCourseUser2");
	}

	/* 시험 신청자 */
	public List<CourseVO> selectAllExamUser2() {
		return sqlSession.selectList("selectAllExamUser2");
	}

	/* 수강 페이징 카운트 */
	public Integer countAllCourseUser(CourseExample example) {
		return sqlSession.selectOne("countAllCourseUser", example);
	}

	/* 시험 신청 페이징 카운트 */
	public Integer countAllExamUser(CourseExample example) {
		return sqlSession.selectOne("countAllExamUser", example);
	}
	
	/* 교재 신청 페이징 카운트 */
	public Integer countAllBookUser(CourseExample example) {
		return sqlSession.selectOne("countAllBookUser", example);
	}

	

	public Integer countAllPkgUser(CourseExample example) {
		return sqlSession.selectOne("countAllPkgUser", example);
	}

	public List<CourseVO> selectAllRateUser(CourseExample example) {
		return sqlSession.selectList("selectAllRateUser", example);
	}

	public void insertPkgCos(CourseVO param) {
		sqlSession.insert("insertPkgCos", param);
	}

	public void courseDelete(CourseVO param) {
		sqlSession.delete("courseDelete", param);
	}

	public void packageDelete(CourseVO param) {
		sqlSession.delete("packageDelete", param);
	}

	/* 수강신청 insert */
	public void insCosUserAdmin(CourseVO param) {
		sqlSession.insert("insCosUserAdmin", param);
	}

	/* 시험신청 insert */
	public void insExamUserAdmin(CourseVO param) {
		sqlSession.insert("insExamUserAdmin", param);
	}
	
	/* 교재 신청 insert */
	public void insBookUserAdmin(CourseVO param) {
		sqlSession.insert("insBookUserAdmin", param);
	}

	/* 수강여부, 회수 리턴 cosuser 테이블 */
	public int selCosUserAdmin(CourseVO param) {
		return sqlSession.selectOne("selCosUserAdmin", param);
	}

	/* 수강여부, 회수 리턴 wiz_lecatt 테이블 */
	public int selCosUserAdminLecAtt(CourseVO param) {
		return sqlSession.selectOne("selCosUserAdminLecAtt", param);
	}

	/* 시험여부, 회수 리턴 */
	public int selExamUserAdmin(CourseVO param) {
		return sqlSession.selectOne("selExamUserAdmin", param);
	}
	
	/* 교재 신청 여부, 회수 리턴 */
	public int selBookUserAdmin(CourseVO param) {
		return sqlSession.selectOne("selBookUserAdmin", param);
	}

	
	public void insCosUserAdmin2(CourseVO param) {
		sqlSession.insert("insCosUserAdmin2", param);
	}

	/* wiz_lecatt insert 수강신청 관리자 */
	public void insCosUserAdminLecAtt(CourseVO param) {
		sqlSession.insert("insCosUserAdminLecAtt", param);
	}

	public void insPkgUserAdmin(CourseVO param) {
		sqlSession.insert("insPkgUserAdmin", param);
	}

	public Integer selMxPkgUser() {
		return sqlSession.selectOne("selMxPkgUser");

	}

	public Integer selPKGCSSN(Integer param) {
		return sqlSession.selectOne("selPKGCSSN", param);

	}

	public void insertPkg(CourseVO param) {
		sqlSession.insert("insertPkg", param);

	}

	public void updatePkg(CourseVO param) {
		sqlSession.update("updatePkg", param);

	}

}
