package com.khsmart.kr;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AppMainSvc {

	@Autowired
	private SqlSessionTemplate sqlSession;

	
	public void insError404(String ipaddr) {
		sqlSession.insert("insError404", ipaddr);
	}

	

}
