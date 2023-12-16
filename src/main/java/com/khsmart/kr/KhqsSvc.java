package com.khsmart.kr;

import java.util.List;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import edumgt.common.util.SearchVO;

@Service
public class KhqsSvc {

	@Autowired
	private SqlSessionTemplate sqlSession;

	/* 시험별 문항수 */
	public String selMxTestQs(String param) {
		return sqlSession.selectOne("selMxTestQs", param);
	}

	/* 시험, 제출자 별 답안 문항수 */
	public String selMxTestUserQs(KhqsVo param) {
		return sqlSession.selectOne("selMxTestUserQs", param);
	}

	/* paging 카운트 */
	public Integer selectCount(SearchVO param) {
		return sqlSession.selectOne("selectCountKhqstn", param);
	}

	/* 문항 목록 */
	public List<?> selectList(SearchVO param) {
		return sqlSession.selectList("selectListKhqstn", param);
	}

	/* 시험지 연결 paging 카운트 */
	public Integer selectCount2(SearchVO param) {
		return sqlSession.selectOne("selectCountKhqstn2", param);
	}

	/* 시험지 연결 문항 목록 */
	public List<?> selectList2(SearchVO param) {
		return sqlSession.selectList("selectListKhqstn2", param);
	}

	/* 시험 뷰어 연결 문항 목록 */
	public List<?> selectList3(String param) {
		return sqlSession.selectList("selectListKhqstn3", param);
	}

	/* max sn */
	public Integer selectKhqsMaxSn() {
		return sqlSession.selectOne("selectKhqsMaxSn");
	}

	/* 문항 상세 목록 - 문항 뷰어 중 */
	public List<?> selQansList(int param) {
		return sqlSession.selectList("selQansList", param);
	}
	
	/* 문항 상세 목록 - 문항 뷰어 중 Q1 */
	public List<?> selQansQ1List(int param) {
		return sqlSession.selectList("selQansQ1List", param);
	}

	/* 문항 저장 */
	public void insertKhqs(KhqsVo khqsvo) {
		sqlSession.insert("insertSelective", khqsvo);
	}

	/* 답안 제출 미달로 제출 답안 삭제 */
	public void delTestUserQs(KhqsVo khqsvo) {
		sqlSession.delete("delTestUserQs", khqsvo);
	}

	/* 문항 답안 저장 */
	public void insertkhqstnans(KhqsVo khqsvo) {
		sqlSession.insert("insertkhqstnans", khqsvo);
	}
	
	/* Q1 문항 답안 업데이트 */
	public void insUpkhqstnansQ1(KhqsVo khqsvo) {
		sqlSession.insert("insUpkhqstnansQ1", khqsvo);
	}

	/* 문항 정답 저장 */
	public void insertkhqstnjungdap() {
		sqlSession.insert("insertkhqstnjungdap");
	}

	/* 문항 정답 저장 1 */
	public void insertkhqstnans1() {
		sqlSession.insert("insertkhqstnans1");
	}

	/* 문항 정답 저장 2 */
	public void insertkhqstnans2() {
		sqlSession.insert("insertkhqstnans2");
	}

	/* 문항 정답 저장 3 */
	public void insertkhqstnans3() {
		sqlSession.insert("insertkhqstnans3");
	}

	/* 문항 정답 저장 4 */
	public void insertkhqstnans4() {
		sqlSession.insert("insertkhqstnans4");
	}

	/* 문항 정답 저장 5 */
	public void insertkhqstnans5() {
		sqlSession.insert("insertkhqstnans5");
	}

	/* 문항 답안 삭제 일괄 삭제 QstSN 으로, 업데이트 용 */
	public void delkhqstnAnsByQst(int param) {
		sqlSession.delete("delkhqstnAnsByQst", param);
	}

	/* 수정 */
	public void updateKhqs(KhqsVo khqsvo) {
		sqlSession.update("updateByPrimaryKey", khqsvo);
	}

	/* 문항 상세 */
	public KhqsVo selectKhqs(int param) {
		return sqlSession.selectOne("selectByPrimaryKey", param);
	}

	/* 문항 위치 step */
	public KhqsVo selStepByStep(KhqsVo param) {
		return sqlSession.selectOne("selStepByStep", param);
	}

	/* 문항 목록 중 시험 기본 정보 */
	public KhqsVo selKhTest(String param) {
		return sqlSession.selectOne("selKhTest", param);
	}

	/*
	 * 시험 봤는지 여부 SELECT COUNT(*) cnt from edmsaveexam WHERE examno = '2309110556'
	 * and usersessionid = 'blue'
	 */
	public String selKhTestUserCnt(KhqsVo param) {
		return sqlSession.selectOne("selKhTestUserCnt", param);
	}

	/* 시험 중 첫 문항 */
	public KhqsVo selectMinKhqs(int param) {
		return sqlSession.selectOne("selectMinKhqs", param);
	}

	/* 시험 중 Next 문항 */
	public KhqsVo selectNextKhqs(KhqsVo khqsvo) {
		return sqlSession.selectOne("selectNextKhqs", khqsvo);
	}

	/* 시험 중 Prev 문항 */
	public KhqsVo selectPrevKhqs(KhqsVo khqsvo) {
		return sqlSession.selectOne("selectPrevKhqs", khqsvo);
	}

	/* 문항 삭제 연동 테이블 전체 */
	public void deleteKhqs(int param) {
		sqlSession.delete("deletekhqstn1", param);
	}

	public void deletekhqstnans1(int param) {
		sqlSession.delete("deletekhqstnans1", param);
	}

	public void deletekhtestqstn1(int param) {
		sqlSession.delete("deletekhtestqstn1", param);
	}

	public void deleteedmsaveexam1(int param) {
		sqlSession.delete("deleteedmsaveexam1", param);
	}
	/* 문항 삭제 연동 테이블 전체 */

	/* 문항 시험지 내 삭제 */
	public void delkhtestqstn(KhqsVo khqsvo) {
		sqlSession.delete("delkhtestqstn", khqsvo);
	}

	/* 문항 시험지 내 저장(시험지 내 문항 순서) */
	public void inskhtestqstn(KhqsVo khqsvo) {
		sqlSession.insert("inskhtestqstn", khqsvo);
	}

	/* Q1 문항 답안 */
	public KhqsVo selQ1RightAns(int param) {
		return sqlSession.selectOne("selQ1RightAns", param);
	}

	/* 시험 초기화 - 시험답안 삭제 */
	public void deledmsaveexamuser(KhqsVo khqsvo) {
		sqlSession.delete("deledmsaveexamuser", khqsvo);
	}

	/* 시험 초기화 전 시험답안 삭제백업 */
	public void bkpedmsaveexamuserhis(KhqsVo khqsvo) {
		sqlSession.insert("bkpedmsaveexamuserhis", khqsvo);
	}

}
