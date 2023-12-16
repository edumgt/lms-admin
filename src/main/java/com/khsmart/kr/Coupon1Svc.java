package com.khsmart.kr;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import edumgt.common.util.SearchVO;

@Service
public class Coupon1Svc {

	@Autowired
	private SqlSessionTemplate sqlSession;


	public Integer selectCoupon1Count(SearchVO param) {
		return sqlSession.selectOne("selectCoupon1Count", param);
	}

	/* 쿠폰 목록 */
	public List<?> selectCoupon1List(SearchVO param) {
		return sqlSession.selectList("selectCoupon1List", param);
	}

	public List<?> selectCpnLcodeList() {
		return sqlSession.selectList("selectCpnLcodeList");
	}

	public List<?> selectCoupon1Excel(SearchVO param) {
		return sqlSession.selectList("selectCoupon1Excel", param);
	}

	/* 쿠폰 저장 */
	public void insertCoupon1(Coupon1VO param) {

		if (param.getCu_no() == null || "".equals(param.getCu_no())) {
			sqlSession.insert("insertCoupon1", param);
		} else {
			sqlSession.update("updateCoupon1", param);
		}

	}

	public List<?> selectCoupon1FileList(String param) {
		return sqlSession.selectList("selectCoupon1FileList", param);
	}

	/* 쿠폰 상세 */
	public Coupon1VO selectCoupon1One(String param) {
		return sqlSession.selectOne("selectCoupon1One", param);
	}

	public String selectMaxCPNO() {
		return sqlSession.selectOne("selectMaxCPNO");
	}

	public void deleteCoupon1One(String param) {
		sqlSession.delete("deleteCoupon1One", param);
	}

}
