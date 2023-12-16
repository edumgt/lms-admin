package com.khsmart.kr;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.ultarischool.chapter.ChapterVO;
import com.ultarischool.usert.UsertVO;
import edumgt.common.util.*;

@Service
public class Member1Svc {

	@Autowired
	private SqlSessionTemplate sqlSession;
	@Autowired
	private DataSourceTransactionManager txManager;
	
	/* 과제 제출 */
	public void insertWorkUser(Posts1VO param) {
		sqlSession.insert("insertWorkUser", param);
	}

	public Member1VO selectMainStat() {
		return sqlSession.selectOne("selectMainStat");
	}

	public Member1VO selectMember1One(Member1VO param) {
		return sqlSession.selectOne("selectMember1One", param);
	}

	public Member1VO selectMember1Read(String param) {
		return sqlSession.selectOne("selectMember1Read", param);
	}

	public Member1VO selectMember1ReadInf(String param) {
		return sqlSession.selectOne("selectMember1ReadInf", param);
	}

	/* 회원 엑셀 업로드 */
	public void insMemberExcel(UsertVO param) {
		sqlSession.insert("insMemberExcel", param);
	}
	
	/* 문항 Q1 엑셀 업로드 */
	public void insQ1Excel(UsertVO param) {
		sqlSession.insert("insQ1Excel", param);
	}

	public void insertMember1One(Member1VO param) {
		sqlSession.insert("insertMember1One", param);
	}

	public void updateMember1One(Member1VO param) {

		sqlSession.update("updateMember1One", param);

	}

	public Integer selectMember1Count(SearchVO param) {
		return sqlSession.selectOne("selectMember1Count", param);
	}

	public List<?> selectMember1List(SearchVO param) {

		return sqlSession.selectList("selectMember1List", param);
	}

	/* 관리자 권한 목록 해당 관리자 코드 */
	public List<?> selectMemberPermiList(SearchVO param) {

		return sqlSession.selectList("selectMemberPermiList", param);
	}

	public void delMemberPermiDel(SearchVO param) {
		sqlSession.delete("delMemberPermiDel", param);
	}

	public void delMemberPermiAdd(SearchVO param) {
		sqlSession.insert("addMemberPermiAdd", param);
	}

	public Integer selectMember1CountInf(SearchVO param) {
		return sqlSession.selectOne("selectMember1CountInf", param);
	}

	public List<?> selectMember1ListInf(SearchVO param) {

		return sqlSession.selectList("selectMember1ListInf", param);
	}

	public Integer selectCode1Count(SearchVO param) {
		return sqlSession.selectOne("selectCode1Count", param);
	}

	public List<?> selectCode1List(SearchVO param) {

		return sqlSession.selectList("selectCode1List", param);
	}

	public List<?> selectCode1SelList() {

		return sqlSession.selectList("selectCode1SelList");
	}

	public Member1VO selectCode1One(String param) {
		return sqlSession.selectOne("selectCode1One", param);
	}

	public void insertCode1One(Member1VO param) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		TransactionStatus status = txManager.getTransaction(def);

		try {

			if (param.getSn().equals("")) {
				sqlSession.insert("insertCode1One", param);
			} else {
				sqlSession.insert("updateCode1One", param);
			}

			txManager.commit(status);
		} catch (TransactionException ex) {
			txManager.rollback(status);

		}
	}

	/* 강의 입력 */
	public void insertChapter(ChapterVO param) {
		sqlSession.insert("insertChapter", param);
	}

	public void insertUsercodeExcel(ChapterVO param) {
		sqlSession.insert("insertUsercodeExcel", param);
	}

	public void insertPermi(Member1VO param) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		TransactionStatus status = txManager.getTransaction(def);

		try {

			sqlSession.insert("insertPermi", param);

			txManager.commit(status);
		} catch (TransactionException ex) {
			txManager.rollback(status);

		}
	}

	public void deleteCode1One(String param) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		TransactionStatus status = txManager.getTransaction(def);

		try {

			sqlSession.insert("deleteCode1One", param);

			txManager.commit(status);
		} catch (TransactionException ex) {
			txManager.rollback(status);

		}
	}

	public String selectMemberPermiOne(SearchVO param) {
		return sqlSession.selectOne("selectMemberPermiOne", param);
	}

	public Integer selectContents1Count(SearchVO param) {
		return sqlSession.selectOne("selectContents1Count", param);
	}

	public List<?> selectContents1List(SearchVO param) {

		return sqlSession.selectList("selectContents1List", param);
	}

	public Integer selectContents12Count(SearchVO param) {
		return sqlSession.selectOne("selectContents12Count", param);
	}

	public List<?> selectContents12List(SearchVO param) {

		return sqlSession.selectList("selectContents12List", param);
	}

}
