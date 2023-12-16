package com.ultarischool.usercode;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;

import com.ultarischool.usercode.UsercodeVO;

@Service
public class UsercodeSvc {
	@Autowired
	private SqlSessionTemplate sqlSession;
	@SuppressWarnings("unused")
	@Autowired
	private DataSourceTransactionManager txManager;

	public List<UsercodeVO> selRadarCode() {
		return this.sqlSession.selectList("selRadarCode");
	}

	/* 코드성 정보 목록 카운팅 */
	public int countAll(UsercodeExample example) {
		return sqlSession.selectOne("countAllCode", example);
	}

	/* 코드성 정보 목록 중 상위코드 셀렉박스 목록 */
	public List<UsercodeVO> selUnionCode(UsercodeExample example) {
		return sqlSession.selectList("selUnionCode", example);
	}

	/* Lec 코드 정보 가져오기 */
	public List<UsercodeVO> selLecCdList() {
		return sqlSession.selectList("selLecCdList");
	}
	
	/* 시험 노출 분류 코드 정보 가져오기 */
	public List<UsercodeVO> selLecCdList2() {
		return sqlSession.selectList("selLecCdList2");
	}

	/* 코드 정보 가져오기 */
	public List<UsercodeVO> selectAll(UsercodeExample example) {
		return sqlSession.selectList("selectAllCode", example);
	}

	/* 게시판 종류 추가 */
	public int insertBBSCat(UsercodeVO record) {
		sqlSession.insert("insertBBSCat", record);
		return 0;
	}

	/* 코드 중 wiz_bbscat 테이블 상세보기 */
	public UsercodeVO selBBSCode(String id) {
		return sqlSession.selectOne("selBBSCode", id);
	}

	/* 코드 중 wiz_bbscat 테이블 레코드 삭제 */
	public int delCode(String code) {
		sqlSession.delete("delCode", code);
		return 0;
	}

	public List<UsercodeVO> selectListCode2(UsercodeExample example) {
		return sqlSession.selectList("selectListCode2", example);
	}

	/* usercode code 정보 입력 */
	public int insertCodet(UsercodeVO record) {
		sqlSession.insert("insertCodet", record);
		return 0;
	}

	public int updateCodet(UsercodeVO record) {
		sqlSession.update("updateCodet", record);
		return 0;
	}

	public List<UsercodeVO> selectByCode1() {
		return sqlSession.selectList("selectByCode1");
	}

	public UsercodeVO selectByPrimaryKey(Integer id) {
		return sqlSession.selectOne("selectCodeOne", id);
	}

	public String selectByCodeUni(String code) {
		return sqlSession.selectOne("selectByCodeUni", code);
	}

	public String selectByCode1Name(String code) {
		return sqlSession.selectOne("selectByCode1Name", code);
	}

	public List<UsercodeVO> selectByCode3(String code3) {
		return sqlSession.selectList("selectByCode3", code3);
	}

	public List<UsercodeVO> selectAll2() {
		return sqlSession.selectList("selectAllCode2");
	}

	public List<Separation> selectFieldSep() {
		return sqlSession.selectList("selectFieldSep");
	}

	public List<Separation> selectTutorSep() {
		return sqlSession.selectList("selectTutorSep");
	}

	/* 시험 상세 중 */
	public List<UsercodeVO> getUsercodeListByCode2(UsercodeExample example) {
		return sqlSession.selectList("getUsercodeListByCode2", example);
	}

	public List<UsercodeVO> selectByCode2(String code2) {
		return sqlSession.selectList("selectByCode2", code2);
	}
	
	/* 관리자 타입 코드 목록 */
	public List<UsercodeVO> selUserAdmin() {
		return sqlSession.selectList("selUserAdmin");
	}
}
