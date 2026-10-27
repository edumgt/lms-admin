package com.ultarischool.usert;

import java.util.List;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

@Service
public class UsertSvc implements com.ultarischool.usert.usertMapper {

	@Autowired
	private SqlSessionTemplate sqlSession;
	@Autowired
	private DataSourceTransactionManager txManager;

	@Autowired
	private com.kh.auth.PasswordService passwordService;

	/* 강사 수 카운팅 */
	public int selectCountHtt(usertExample example) {
		return sqlSession.selectOne("selectCountHtt", example);
	}

	/* 강사 목록 */
	public List<UsertVO> selectHtt(usertExample example) {
		return sqlSession.selectList("selectHtt", example);
	}

	/* 회원 상세 */
	public UsertVO selectUserHong(String userid) {
		return sqlSession.selectOne("selectUserHong", userid);
	}

	/* 회원 상세 중 수강목록 */
	public List<UsertVO> selVwcosinfo(String userid) {
		return sqlSession.selectList("selVwcosinfo", userid);
	}

	/* 회원 상세 중시험목록 */
	public List<UsertVO> selExaminfo(String userid) {
		return sqlSession.selectList("selExaminfo", userid);
	}

	/* 회원 상세 중 회원작성 게시물 목록 */
	public List<UsertVO> selUserQna(String userid) {
		return sqlSession.selectList("selUserQna", userid);
	}

	/* 회원 마일리지 상세 */
	public List<com.khsmart.kr.MileVO> selectUserMile(String userid) {
		return sqlSession.selectList("selectUserMile", userid);
	}

	/* 관리자 목록 일반 회원 테이블과 다름 */
	public List<UsertVO> selectAllStaff(usertExample example) {
		return sqlSession.selectList("selectAllStaff", example);
	}

	/* 관리자 상세 */
	public UsertVO selectStaffBySn(String userid) {
		return sqlSession.selectOne("selectStaffBySn", userid);
	}

	/* 회원비번 갱신 md5 */
	public int UserPwEncUpdate(usert record) {
		sqlSession.update("UserPwEncUpdate", record);
		return 0;

	}

	public List<UsertVO> selUserLike(String userid) {
		return sqlSession.selectList("selUserLike", userid);
	}

	public List<UsertVO> selTtLecList(String userid) {
		return sqlSession.selectList("selTtLecList", userid);
	}

	/* 회원 목록 조회 카운트 */
	public int selectCountByUsertypecode(usertExample example) {
		return sqlSession.selectOne("selectCountByUsertypecodeHongji", example);
	}

	public List<UsertVO> selectByUsertypecode(usertExample example) {
		return sqlSession.selectList("selUserlistKh", example);
	}

	/* 수강생 회원 목록 */
	public List<UsertVO> selUserlistKh(usertExample example) {
		return sqlSession.selectList("selUserlistKh", example);
	}

	/* 수강생 회원 목록 엑셀 */
	public List<UsertVO> selUserExcelKh(usertExample example) {
		return sqlSession.selectList("selUserExcelKh", example);
	}

	public List<vwctusdtt> selectByTTContact(int ctusdtlsn) {
		return sqlSession.selectList("selectByTTContact", ctusdtlsn);
	}

	public List<usert> selectBnkCode() {
		return sqlSession.selectList("selectBnkCode");
	}

	public List<UsertVO> selectUserStSrch(String param) {
		return sqlSession.selectList("selectUserStSrch", param);
	}

	@Override
	public int countByExample(usertExample example) {
		return sqlSession.selectOne("countByExampleUsert", example);
	}

	public int selMaxUserNo() {
		return sqlSession.selectOne("selMaxUserNo");
	}

	@Override
	public int deleteByExample(usertExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int deleteByPrimaryKey(Integer sn) {
		sqlSession.delete("deleteByPrimaryKeyUsert", sn);
		return 0;
	}

	public void deleUserMember(Integer sn) {
		sqlSession.delete("deleUserMember", sn);

	}

	@Override
	public int insert(usert record) {

		sqlSession.insert("insertUsert", record);

		return 0;
	}

	/* 관리자 등록 */
	public int insertStaff(UsertVO staffVO) {
		staffVO.setPasswd(passwordService.hash(staffVO.getPasswd()));
		sqlSession.insert("insertStaff", staffVO);
		return 0;
	}

	public int insertSchTer(usert record) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		TransactionStatus status = txManager.getTransaction(def);

		try {

			sqlSession.insert("insertSelectiveUsert", record);

			txManager.commit(status);
		} catch (TransactionException ex) {
			txManager.rollback(status);

		}

		return 0;
	}

	@Override
	public int insertSelective(usert record) {
		// TODO Auto-generated method stub
		return 0;
	}

	public int insertStudentByTeacher(usert usert) {
		sqlSession.insert("insertStudentByTeacher", usert);
		return 0;
	}

	@Override
	public List<usert> selectByExample(usertExample example) {
		return sqlSession.selectList("selectByExampleUsert", example);
	}

	public List<usert> selectByExample2(usertExample example) {
		return sqlSession.selectList("selectByExampleUsert2", example);
	}

	public List<usert> selectAll(usert usert) {
		return sqlSession.selectList("selectAllUsert", usert);
	}

	public List<usert> selectAll2(usert usert) {
		return sqlSession.selectList("selectAllUsert2", usert);
	}

	public List<usert> selectCtUserInfo(usert usert) {
		return sqlSession.selectList("selectCtUserInfo", usert);
	}

	public Integer countAllStaff(usertExample example) {
		return sqlSession.selectOne("countAllStaff", example);
	}

	@Override
	public usert selectByPrimaryKey(Integer sn) {
		return sqlSession.selectOne("selectByPrimaryKeyUsert", sn);
	}

	public usert selectByPrimaryKeyUid(String userid) {
		return sqlSession.selectOne("selectByPrimaryKeyUsertUid", userid);
	}

	public usert selectByPrimaryKey2(Integer sn) {
		return sqlSession.selectOne("selectByPrimaryKeyUsert2", sn);
	}

	public usert selectUserInfo(usert record) {
		return sqlSession.selectOne("selectUserInfoHong", record);
	}

	/* 관리자 로그인: BCrypt 검증, 기존 MD5 해시는 로그인 성공 시 BCrypt 로 전환 */
	public usert selectLoginHtt(usert record) {
		usert user = sqlSession.selectOne("selectLoginHtt", record);
		if (user == null || !passwordService.matches(record.getUserpw(), user.getUserpw())) {
			return null;
		}
		if (passwordService.needsUpgrade(user.getUserpw())) {
			java.util.Map<String, Object> param = new java.util.HashMap<>();
			param.put("id", user.getUserid());
			param.put("passwd", passwordService.hash(record.getUserpw()));
			sqlSession.update("updateAdminPasswd", param);
		}
		user.setUserpw(null); // never hand the hash to callers
		return user;
	}

	@Override
	public int updateByExampleSelective(usert record, usertExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public int updateByExample(usert record, usertExample example) {
		// TODO Auto-generated method stub
		return 0;
	}

	/* 회원 탈퇴 */
	public void studentSignOut(usert record) {
		sqlSession.update("studentSignOut", record);

	}

	@Override
	public int updateByPrimaryKeySelective(usert record) {
		return 0;
	}

	public String selUCode(String utjcode) {
		return sqlSession.selectOne("selUCode", utjcode);
	}

	/* 수강생 정보 수정 */
	@Override
	public int updateByPrimaryKey(usert record) {
		sqlSession.update("updateByPrimaryKeyUsert", record);
		return 0;

	}

	public int updateStaff(UsertVO record) {
		sqlSession.update("updateStaff", record);
		return 0;

	}

	public int insertCtudSt(usert usert) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
		TransactionStatus status = txManager.getTransaction(def);

		try {

			sqlSession.insert("insertCtudSt", usert);

			txManager.commit(status);
		} catch (TransactionException ex) {
			txManager.rollback(status);

		}

		return 0;
	}

}
