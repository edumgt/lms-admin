package com.khsmart.survey;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SurveySvc implements SurveyMapper {

	@Autowired
	private SqlSessionTemplate sqlSession;

	/* 시험 리스트 중 관리자 시험 답안 삭제 */
	public void delAdminExamAns() {
		sqlSession.delete("delAdminExamAns");
	}

	/* 시험 리스트 */
	public List<Survey> getSurveyList(SurveyExample example) {
		return sqlSession.selectList("getSurveyList", example);
	}

	/* 상세보기 */
	public Survey getSurvey(Integer sn) {
		return sqlSession.selectOne("getSurvey", sn);
	}

	/* 시험 신규 저장 */
	public void testInsert(Survey survey) {
		sqlSession.insert("testInsert", survey);
	}

	/* 시험 서브 저장 */
	public void testInsertSub(Survey survey) {
		sqlSession.insert("testInsertSub", survey);
	}

	/* 시험 삭제 */
	public void delTest(String testcode) {
		sqlSession.delete("delTest", testcode);
	}
	/* 시험 부가 정보 삭제 */
	public void delTestSub(String testcode) {
		sqlSession.delete("delTestSub", testcode);
	}
	/* 시험 답안 제출 정보 삭제 */
	public void delTestAns(String testcode) {
		sqlSession.delete("delTestAns", testcode);
	}
	/* 시험 문항 연결 rel 삭제 */
	public void delTestQQQ(String testcode) {
		sqlSession.delete("delTestQQQ", testcode);
	}
	/* 시험 신청 삭제 */
	public void delTestORDER1(String testcode) {
		sqlSession.delete("delTestORDER1", testcode);
	}
	
	

	/* 시험지 목록 중 카운트 */
	public Integer countBySvtype(SurveyExample example) {
		return sqlSession.selectOne("countBySvtype", example);
	}

	public String getMxSN() {
		return sqlSession.selectOne("getMxSN");
	}

	/* 시험정보 저장 1 */
	public void updateSurveyByTcode1(Survey survey) {
		sqlSession.update("updateSurveyByTcode1", survey);
	}

	/* 시험정보 저장 2 */
	public void updateSurveyByTcode2(Survey survey) {
		sqlSession.update("updateSurveyByTcode2", survey);
	}

	public Integer updateSurveyBySn(Survey survey) {
		return sqlSession.update("updateSurveyBySn", survey);
	}

	public Integer insertSurvey(Survey survey) {
		return sqlSession.insert("insertSurvey", survey);
	}

	public Integer deleteSurvey(Integer sn) {
		return sqlSession.delete("deleteSurvey", sn);
	}

	/* 시험 목록 */
	public List<Survey> getAllSurveyList() {
		return sqlSession.selectList("getAllSurveyList");
	}

}
