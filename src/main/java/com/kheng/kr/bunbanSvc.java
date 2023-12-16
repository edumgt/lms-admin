package com.kheng.kr;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edumgt.common.util.SearchVO;

@Service
public class bunbanSvc {

	@Autowired
	private SqlSessionTemplate sqlSession;

	public Integer selectCoupon1Count(SearchVO param) {
		return sqlSession.selectOne("selectBunbanCount", param);
	}
	
	/* 클래스별 공지 목록 */
	public List<?> selBunbanBBs(String bbstype) {
		return sqlSession.selectList("selBunbanBBs", bbstype);
	}

	/* 분반 목록 */
	public List<?> selectCoupon1List(SearchVO param) {
		return sqlSession.selectList("selectBunbanList", param);
	}
	
	/* 일정 있는지 확인 */
	public Integer selCalBunSche(bunbanVO param) {
		return sqlSession.selectOne("selCalBunSche", param);
	}

	/* 일정 저장 */
	public void insCalBunSche(bunbanVO param) {
		sqlSession.insert("insCalBunSche", param);
	}
	
	/* 클래스 공지 저장 */
	public void bbBbsSave(bunbanVO param) {
		sqlSession.insert("bbBbsSave", param);
	}
	
	/* 클래스 공지 삭제 */
	public void bbBbsDel(String param) {
		sqlSession.delete("bbBbsDel", param);
	}
	
	/* 일정 삭제 */
	public void delCalBunSche(String param) {
		sqlSession.insert("delCalBunSche", param);
	}

	/* 분반 저장 */
	public void insertCoupon1(bunbanVO param) {
		if (param.getCu_no() == null || "".equals(param.getCu_no())) {
			sqlSession.insert("insertBunban", param);
		} else {
			sqlSession.update("updateBunban", param);
		}

	}

	/* 분반 상세 */
	public bunbanVO selectBunbanOne(String param) {
		return sqlSession.selectOne("selectBunbanOne", param);
	}

	/* 미 배정 학생 목록 상세 */
	public List<?> selbunuser1(String param) {
		return sqlSession.selectList("selbunuser1", param);
	}

	/* 배정 학생 목록 상세 */
	public List<?> selbunuser2(String param) {
		return sqlSession.selectList("selbunuser2", param);
	}
	
	/* 미 배정 강좌 목록 상세 */
	public List<?> selbunlec1(String param) {
		return sqlSession.selectList("selbunlec1", param);
	}

	/* 배정 강좌 목록 상세 */
	public List<?> selbunlec2(String param) {
		return sqlSession.selectList("selbunlec2", param);
	}

	public String selectMaxBBNO() {
		return sqlSession.selectOne("selectMaxBBNO");
	}

	public void deleteCoupon1One(String param) {
		sqlSession.delete("deleteBunbanOne", param);
	}

	/* 배정 클래스,반에서 회원 제외 */
	public void delBUmeminfo(bunbanVO param) {
		sqlSession.delete("delBUmeminfo", param);
	}
	/* 배정 클래스,반에서 회원 제외 시 수강 삭제 */
	public void delBUsugang(bunbanVO param) {
		sqlSession.delete("delBUsugang", param);
	}
	

	public void insBUmeminfo(bunbanVO param) {
		sqlSession.insert("insBUmeminfo", param);
	}
	
	public void delBUotherinfo(bunbanVO param) {
		sqlSession.delete("delBUotherinfo", param);
	}

	public void insBUotherinfo(bunbanVO param) {
		sqlSession.insert("insBUotherinfo", param);
	}

}
