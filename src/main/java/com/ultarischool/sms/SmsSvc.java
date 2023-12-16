package com.ultarischool.sms;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

@SuppressWarnings("unused")
@Service
public class SmsSvc {

	@Autowired
	private SqlSessionTemplate sqlSession;
	@Autowired
	private DataSourceTransactionManager txManager;
	
	
	public sms selectUserNotSuryo() {
		return sqlSession.selectOne("selectUserNotSuryo");
	}
	
	public int UpUserSuryo(int sn) {
		sqlSession.update("UpUserSuryo", sn);
		return 0;
	}
	
	public void upCosUserNot2Status(String idx) {
		sqlSession.update("upCosUserNot2Status", idx);
		
	}
	
	public sms selectUserNot() {
		return sqlSession.selectOne("selectUserNot");
	}
	
	public sms selectUserNot2() {
		return sqlSession.selectOne("selectUserNot2");
	}
	
	public sms selectCosUserNot() {
		return sqlSession.selectOne("selectCosUserNot");
	}
	
	/* 배송 알림톡 */
	public sms selectCosUserNot2() {
		return sqlSession.selectOne("selectCosUserNot2");
	}
	
	public int UpUserNot(String uid) {
		sqlSession.update("UpUserNot", uid);
		return 0;
	}
	
	public int UpCosUserNot(int coursesn) {
		sqlSession.update("UpCosUserNot", coursesn);
		return 0;
	}
	
	public int UpUserNot2(String uid) {
		sqlSession.update("UpUserNot2", uid);
		return 0;
	}
	
	public int UpCosUserNot2(int coursesn) {
		sqlSession.update("UpCosUserNot2", coursesn);
		return 0;
	}
	

	public int countByExample(smsExample example) {
		return sqlSession.selectOne("countByExampleSMS", example);
	}

	public int deleteByExample(smsExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	public int deleteByPrimaryKey(Integer sn) {
		sqlSession.delete("deleteByPrimaryKeySMS", sn);
		return 0;
	}

	public int insert(sms record) {
		sqlSession.insert("insertSMS", record);
		return 0;
	}

	public int insertSelective(sms record) {
		// TODO Auto-generated method stub
		return 0;
	}

	public List<sms> selectByExample(smsExample example) {
		return sqlSession.selectList("selectByExampleSMS", example);
	}

	public sms selectByPrimaryKey(Integer sn) {
		return sqlSession.selectOne("selectByPrimaryKeySMS", sn);
	}
	
	

	public int updateByExampleSelective(sms record, smsExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	public int updateByExample(sms record, smsExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	public int updateByPrimaryKeySelective(sms record) {
		// TODO Auto-generated method stub
		return 0;
	}

	public int updateByPrimaryKey(sms sms) {
		sqlSession.update("updateByExampleSMS", sms);
		return 0;
	}

}
