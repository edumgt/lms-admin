package com.ultarischool.hpbanner;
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
public class HpbannerSvc implements com.ultarischool.hpbanner.hpbannerMapper{

	@Autowired
	private SqlSessionTemplate sqlSession;    
	@Autowired
	private DataSourceTransactionManager txManager;
	
	


	@Override
	public int countByExample(hpbannerExample example) {
		return sqlSession.selectOne("countByExampleHb", example);
	}
	
	public int countByExampleSLB(hpbannerExample example) {
		return sqlSession.selectOne("countByExampleSLB", example);
	}
	
	@Override
	public List<hpbanner> selectByExample(hpbannerExample example) {
		return sqlSession.selectList("selectByExampleHb", example);
	}
	
	public List<hpbanner> selectByExampleSLB(hpbannerExample example) {
		return sqlSession.selectList("selectByExampleSLB", example);
	}

	@Override
	public int deleteByExample(hpbannerExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int deleteByPrimaryKey(Integer sn) {
		sqlSession.delete("deleteByPrimaryKeyHb",sn);
		return 0;
	}
	
	public int deleteByPrimaryKeySLB(Integer sn) {
		sqlSession.delete("deleteByPrimaryKeySLB",sn);
		return 0;
	}

	@Override
	public int insert(hpbanner record) {
		sqlSession.insert("insertHb",record);
		return 0;
	}
	
	public int insertSLB(hpbanner record) {
		sqlSession.insert("insertSLB",record);
		return 0;
	}

	@Override
	public int insertSelective(hpbanner record) {
		// TODO Auto-generated method stub
		return 0;
	}

	

	@Override
	public hpbanner selectByPrimaryKey(Integer sn) {
		return sqlSession.selectOne("selectByPrimaryKeyHb", sn);
	}
	
	public hpbanner selectByPrimaryKeySLB(Integer sn) {
		return sqlSession.selectOne("selectByPrimaryKeySLB", sn);
	}

	@Override
	public int updateByExampleSelective(hpbanner record, hpbannerExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByExample(hpbanner record, hpbannerExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByPrimaryKeySelective(hpbanner record) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByPrimaryKey(hpbanner hpbanner) {
		sqlSession.update("updateByExampleHb",hpbanner);
		return 0;
	}
	
	
	public int updateByPrimaryKeySLB(hpbanner hpbanner) {
		sqlSession.update("updateByExampleSLB",hpbanner);
		return 0;
	}
	


	
	
}
