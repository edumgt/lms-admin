package com.ultarischool.notice;

import java.util.List;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import edumgt.common.util.FileVO;

@Service
public class Posts1Svc {

	@Autowired
	private SqlSessionTemplate sqlSession;

	public void Posts1Delete(String param) {

		sqlSession.delete("posts1Delete", param);
	}

	/* 공지 사항 목록 */
	public List<?> selectPosts1List(SearchVO param) {

		return sqlSession.selectList("selectPosts1List", param);
	}

	/* 공지 사항 상세 */
	public Posts1VO selectPosts1One(String param) {
		return sqlSession.selectOne("selectPosts1One", param);
	}

	/* 수강 후기 */
	public List<?> selectStudyPosts1List(SearchVO param) {
		return sqlSession.selectList("selectStudyPosts1List", param);
	}

	/* 수강 후기 리스트용 카운트 */
	public Integer selectStudyPosts1Count(SearchVO param) {
		return sqlSession.selectOne("selectStudyPosts1Count", param);
	}

	/* 수강 후기 메인노출 */
	public void postUpMain(String sn) {
		sqlSession.update("postUpMain", sn);
	}

	/* 수강 후기 메인 비노출 */
	public void postUpMain2(String sn) {
		sqlSession.update("postUpMain2", sn);
	}

	/* 공지사항 수정 */
	public void updNotice(Posts1VO posts1Info) {

		sqlSession.update("updNotice", posts1Info);

	}

	public String selectElsName(Integer etcgoid) {
		return sqlSession.selectOne("selectElsName", etcgoid);
	}

	/* 일정 view */
	public calendar selectCalOne(String param) {
		return sqlSession.selectOne("selectCalOne", param);
	}

	public void deleteCalOne(String param) {

		sqlSession.delete("deleteCalOne", param);

	}

	public void insertCalOne(calendar param) {

		if (param.getSn() != null && !param.getSn().equals("")) {
			sqlSession.update("updateCalOne", param);
		} else {

			sqlSession.insert("insertCalOne", param);
		}

	}

	/* 일정 가져오기 */
	public List<?> selectCalList() {
		return sqlSession.selectList("selectCalList");
	}

	public List<Posts1VO> selListB2B() {
		return sqlSession.selectList("selListB2B");
	}

	public void insertPosts1One(Posts1VO param) {

		sqlSession.insert("insertPosts1One", param);

	}

	/* 공지사항 입력 */
	public void insNotice(Posts1VO param) {

		sqlSession.insert("insNotice", param);

	}

	public void insertPosts1(Posts1VO param, List<FileVO> filelist, String[] fileno) {

		for (FileVO f : filelist) {

			param.setImgfile(f.getFilename());
		}

		sqlSession.insert("insertPosts1One", param);

	}

	public void insertB2BBoard(Posts1VO param) {
		DefaultTransactionDefinition def = new DefaultTransactionDefinition();
		def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

		sqlSession.insert("insertB2BBoard", param);

	}

	public void updatePosts1(Posts1VO param, List<FileVO> filelist, String[] fileno) {

		for (FileVO f : filelist) {

			param.setImgfile(f.getFilename());

		}

		if (!param.getImgfile().equals("")) {
			sqlSession.update("updatePosts1One", param);
		} else {

			sqlSession.update("updatePosts11One", param);
		}

	}

	public Integer selectPosts1Count(SearchVO param) {
		return sqlSession.selectOne("selectPosts1Count", param);
	}

	public Integer selectB2BBoardCount(SearchVO param) {
		return sqlSession.selectOne("selectB2BBoardCount", param);
	}

	public List<?> selectB2BBoardList(SearchVO param) {

		return sqlSession.selectList("selectB2BBoardList", param);
	}

}
