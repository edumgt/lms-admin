package com.ultarischool.chapter;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class ChapterSvc {
	@Autowired
	private SqlSessionTemplate sqlSession;
	

	/*  동영상 강의 입력 */
	public void insertChapter(ChapterVO param) {
		sqlSession.insert("insertChapter", param);
	}

	/*  동영상 강의 수정 */
	public void updateChapter(ChapterVO param) {
		sqlSession.update("updateChapter", param);
	}

	/*  동영상 강의 목록 */
	public List<ChapterVO> selectAllChapter(ChapterExample example) {
		return sqlSession.selectList("selectAllChapter", example);
	}

	/*  동영상 강의 상세 */
	public ChapterVO selectChapterOne(Integer param) {
		return sqlSession.selectOne("selectChapterOne", param);
	}

	/* 강의목록 중 패키지 아닌 단일 강좌 목록 */
	public List<ChapterVO> selListCourseHong2() {
		return sqlSession.selectList("selListCourseHong2");
	}

	/* 강좌명 조회 단일 쿼리 */
	public ChapterVO selCourseTitle(Integer param) {
		return sqlSession.selectOne("selCourseTitle", param);
	}

	/* 동영상 강의 갯수 */
	public Integer countAllChapter(ChapterExample example) {
		return sqlSession.selectOne("countAllChapter", example);
	}

	/* 동영상 강의 삭제 */
	public void deleteChapter(ChapterVO param) {
		sqlSession.delete("deleteChapter", param);
	}

	/* 강좌 목록 sel */
	public List<ChapterVO> selListCourse() {
		return sqlSession.selectList("selListCourseHong");
	}
	
	/* 시험 목록 sel */
	public List<ChapterVO> selListExam() {
		return sqlSession.selectList("selListExam");
	}
	
	/* 교재 목록 sel */
	public List<ChapterVO> selListBook() {
		return sqlSession.selectList("selListBook");
	}

	/* 강좌 목록 셀렉 박스용 */
	public List<ChapterVO> selListCourseHong() {
		return sqlSession.selectList("selListCourseHong");
	}
	
	/* 상품 목록 전체 셀렉 박스용 */
	public List<ChapterVO> selListProductHJ() {
		return sqlSession.selectList("selListProductHJ");
	}

	public List<ChapterVO> selListPkg2() {
		return sqlSession.selectList("selListPkg2");
	}

	public ChapterVO selectChapterOneOrd(ChapterVO param) {
		return sqlSession.selectOne("selectChapterOneOrd", param);
	}

}
