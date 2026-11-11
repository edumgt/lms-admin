package com.ultarischool.surveypool;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

@Service
public class SurveypoolSvc implements com.ultarischool.surveypool.surveypoolMapper {

	@Autowired
	private SqlSessionTemplate sqlSession;

	/* 문항 답안 여부 */
	public String getEdmExamKh(surveypool record) {
		return sqlSession.selectOne("getEdmExamKh", record);
	}
	
	/* 문항 답안 여부 Bean */
	public surveypool getEdmExamKh2(surveypool record) {
		return sqlSession.selectOne("getEdmExamKh2", record);
	}

	/* 시험 여부 */
	public String getExamyn(surveypoolExample record) {
		return sqlSession.selectOne("getExamyn", record);
	}

	/* 시험 결과 */
	public List<surveypoolExample> selectByExamplers(surveypoolExample record) {
		return sqlSession.selectList("getExamResultUser", record);
	}

	/* 시험시간 분단위 */
	public String getTimeTestMn(surveypool record) {
		return sqlSession.selectOne("getTimeTestMn", record);
	}

	/* 시험지 종류 */
	public String getExamType(surveypool record) {
		return sqlSession.selectOne("getExamType", record);
	}

	// exam insert
	public int insertEdmExam(surveypoolExample record) {
		sqlSession.insert("insertEdmExam", record);
		return 0;
	}

	// 문항 답안 시험 창에서 insert
	public int insertEdmExamKh(surveypoolExample record) {
		sqlSession.insert("insertEdmExamKh", record);
		return 0;
	}

	/* 문항 저장 */
	public void insQstnHJ(surveypool record) {
		sqlSession.insert("insQstnHJ", record);

	}

	public void upQstnHJ(surveypool record) {
		sqlSession.update("upQstnHJ", record);

	}

	public void upQstnHJ2(surveypool record) {
		sqlSession.update("upQstnHJ2", record);

	}

	public void delQstnHJ(surveypool record) {
		sqlSession.delete("delQstnHJ", record);

	}

	public int getSvynoUuid(surveypoolExample example) {
		return sqlSession.selectOne("getSvynoUuid", example);
	}

	public int countByExample2(surveypoolExample example) {
		return sqlSession.selectOne("countByExampleSp2", example);
	}

	@Override
	public int deleteByExample(surveypoolExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int deleteByPrimaryKey(Integer sn) {
		return sqlSession.delete("deleteByPrimaryKeySp", sn);
	}

	@Override
	public int insert(surveypool record) {
		sqlSession.insert("insertSp2", record);
		return 0;
	}

	public int deleteSvy(Integer sn) {
		sqlSession.delete("deleteSvy", sn);
		return 0;
	}

	public int insertSvypool(surveypool record) {
		sqlSession.insert("insertSp", record);
		return 0;
	}

	public List<surveypool> selectListSvType() {
		return sqlSession.selectList("selectListSvType");
	}

	public List<surveypool> selectListSvy() {
		return sqlSession.selectList("selectListSvy");
	}

	public List<surveypool> selectCdCtusfk() {
		return sqlSession.selectList("selectCdCtusfk");
	}

	@Override
	public int insertSelective(surveypool record) {
		// TODO Auto-generated method stub
		return 0;
	}

	public int insertCtCdSN(surveypool record) {
		sqlSession.insert("insertCtCdSN", record);
		return 0;
	}

	public int updateCtCdSN(surveypool record) {
		sqlSession.update("updateCtCdSN", record);
		return 0;
	}

	public String selMaxSn() {
		return sqlSession.selectOne("selMaxSn");
	}

	public String selectOneCtSn(int sn) {
		return sqlSession.selectOne("selectOneCtSn", sn);
	}

	@Override
	public List<surveypool> selectByExample(surveypoolExample example) {
		return sqlSession.selectList("selectByExampleSp", example);
	}

	/* 시험지 별 문항 정보 가져오기 — 문항관리 그리드 전용(페이징). 응시 화면은 selectByExample(전체 문항)을 쓴다. */
	public List<surveypool> selectQstn(surveypoolExample example) {
		return sqlSession.selectList("selectByExampleSpPaged", example);
	}

	@Override
	public int countByExample(surveypoolExample example) {
		return sqlSession.selectOne("countByExampleSp", example);
	}

	public List<surveypool> selectByExample2(surveypoolExample example) {
		return sqlSession.selectList("selectByExampleSp2", example);
	}

	@Override
	public surveypool selectByPrimaryKey(Integer sn) {
		return sqlSession.selectOne("selectByPrimaryKeySp", sn);

	}

	/* 문항 상세 */
	public surveypool qstnRead(Integer idx) {
		return sqlSession.selectOne("qstnRead", idx);

	}

	public surveypool selectByPrimaryKey2(Integer sn) {
		return sqlSession.selectOne("selectByPrimaryKeySp2", sn);
	}

	@Override
	public int updateByExampleSelective(surveypool record, surveypoolExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByExample(surveypool record, surveypoolExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByPrimaryKeySelective(surveypool record) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByPrimaryKey(surveypool record) {
		sqlSession.update("updateByPrimaryKeySp", record);
		return 0;
	}

	public int updateByPrimaryKey2(surveypool record) {
		sqlSession.update("updateByPrimaryKeySp2", record);
		return 0;
	}

	public int updateBySn(surveypool surveypool) {
		return sqlSession.update("updateBySn", surveypool);
	}

	public List<surveypool> getSurveypoolListBySvyno(int svyno) {
		return sqlSession.selectList("getSurveypoolListBySvyno", svyno);
	}

}
