package main.java.app.hgm.member;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

@Service
public class MemberSvc {

	@Autowired
	private SqlSessionTemplate sqlSession;

	@Autowired
	private DataSourceTransactionManager txManager;

	public MemberVO selectMemberLogin(MemberVO param) {
		return (MemberVO) this.sqlSession.selectOne("selectMemberLogin", param);
	}

	
	public MemberVO selectMemberRead(String param) {
		return (MemberVO) this.sqlSession.selectOne("selectMemberRead", param);
	}

	public Integer selDupUserid(String param) {
		return (Integer) this.sqlSession.selectOne("selDupUserid", param);
	}

	public Integer selMemReserve(String param) {
		return (Integer) this.sqlSession.selectOne("selMemReserve", param);
	}

	public void insertMemberJoin(MemberVO param) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(0);
		TransactionStatus status = this.txManager.getTransaction(def);
		try {
			this.sqlSession.insert("insertMemberJoin", param);
			this.txManager.commit(status);
		} catch (TransactionException ex) {
			this.txManager.rollback(status);
		}
	}

	public void updateMember(MemberVO param) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(0);
		TransactionStatus status = this.txManager.getTransaction(def);
		try {
			this.sqlSession.update("updateMember", param);
			this.txManager.commit(status);
		} catch (TransactionException ex) {
			this.txManager.rollback(status);
		}
	}
}
