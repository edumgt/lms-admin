package com.khsmart.kr;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import edumgt.common.util.SearchVO;




@Service
public class StatSvc {

	@Autowired
	private SqlSessionTemplate sqlSession;
	
	
	public List<?> selectExcelTblColList(SearchVO param) {
		return sqlSession.selectList("selectExcelTblColList", param);
	}
	
	
	public List<?> selectAreaCusStat() {
		return sqlSession.selectList("selectAreaCusStat");
	}
	
	public List<?> selectComtypeCusStat(StatVO param) {
		return sqlSession.selectList("selectComtypeCusStat", param);
	}
	
	public Integer selectVmonthCount(SearchVO param) {
		return sqlSession.selectOne("selectVmonthCount", param);
	}
	
	public Integer selectVmonthCountT(SearchVO param) {
		return sqlSession.selectOne("selectVmonthCountT", param);
	}
	
	public String selectVmonthSum(SearchVO param) {
		return sqlSession.selectOne("selectVmonthSum", param);
	}
	
	public String selectVmonthSumT(SearchVO param) {
		return sqlSession.selectOne("selectVmonthSumT", param);
	}
	
	public String selectVmonthCnt(SearchVO param) {
		return sqlSession.selectOne("selectVmonthCnt", param);
	}
	
	public String selectVmonthCntT(SearchVO param) {
		return sqlSession.selectOne("selectVmonthCntT", param);
	}

	public List<?> selectVmonth(SearchVO param) {

		return sqlSession.selectList("selectVmonth", param);
	}
	
	public List<?> selectVmonthT(SearchVO param) {

		return sqlSession.selectList("selectVmonthT", param);
	}
	
	
	public Integer selectVmonthCount2(SearchVO param) {
		return sqlSession.selectOne("selectVmonthCount2", param);
	}
	
	public String selectVmonthSum2(SearchVO param) {
		return sqlSession.selectOne("selectVmonthSum2", param);
	}
	
	
	public String selectCurMonthDiff(SearchVO param) {
		return sqlSession.selectOne("selectCurMonthDiff", param);
	}
	
	

	public List<?> selectVmonth2(SearchVO param) {

		return sqlSession.selectList("selectVmonth2", param);
	}
	
	public Integer selectFaxMonthCount(SearchVO param) {
		return sqlSession.selectOne("selectFaxMonthCount", param);
	}

	public List<?> selectFaxMonth(SearchVO param) {
		return sqlSession.selectList("selectFaxMonth", param);
	}
	
	public Integer selectFaxResultCount(SearchVO param) {
		return sqlSession.selectOne("selectFaxResultCount", param);
	}

	public List<?> selectFaxResult(SearchVO param) {
		return sqlSession.selectList("selectFaxResult", param);
	}
	
	public Integer selectFaxMonthCountNot(SearchVO param) {
		return sqlSession.selectOne("selectFaxMonthCountNot", param);
	}

	public List<?> selectFaxMonthNot(SearchVO param) {

		return sqlSession.selectList("selectFaxMonthNot", param);
	}
	
	
	public List<?> selectMonthlyStatistics(SearchVO param) {

		return sqlSession.selectList("selectMonthlyStatistics", param);
	}
	
	public List<?> selectMonthlyStatisticsLeft(SearchVO param) {

		return sqlSession.selectList("selectMonthlyStatisticsLeft", param);
	}
	
	/* 수강료 별 분포 */
	public List<?> selectMonthlyStatistics2(SearchVO param) {

		return sqlSession.selectList("selectMonthlyStatistics2", param);
	}
	
	
	
	

}
