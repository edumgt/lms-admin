package main.java.app.hgm.course;

import java.util.List;
import main.java.app.hgm.chapter.ChapterVO;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

@Service
public class CourseSvc {

	@Autowired
	private SqlSessionTemplate sqlSession;

	
	public List<CourseVO> selectMyTest(CourseExample example) {
		return this.sqlSession.selectList("selectMyTest", example);
	}
	
	/* 마이페이지 시험 결재 내역 */
	public List<CourseVO> selectMyTest2(CourseExample example) {
		return this.sqlSession.selectList("selectMyTest2", example);
	}
	
	/* 마이페이지 시험 결재 내역 없을 경우 저장 */
	public void insTestReq2(String memid) {
		this.sqlSession.insert("insTestReq2", memid);
	}
	

	public Integer countCP(CourseExample example) {
		return (Integer) this.sqlSession.selectOne("countCP", example);
	}

	/* 홈피 교재 목록 */
	public List<CourseVO> selectBook(CourseExample example) {
		return this.sqlSession.selectList("selectBook", example);
	}
	
	/* */
	public List<CourseVO> selectCP(CourseExample example) {
		return this.sqlSession.selectList("selectCP", example);
	}

	public Integer countCourse(CourseExample example) {
		return (Integer) this.sqlSession.selectOne("countCourse", example);
	}

	public List<CourseVO> selectCourse(CourseExample example) {
		return this.sqlSession.selectList("selectCourse", example);
	}

	public List<CourseVO> selectMainCourse1() {
		return this.sqlSession.selectList("selectMainCourse01");
	}

	public List<CourseVO> selectMainCourse2() {
		return this.sqlSession.selectList("selectMainCourse02");
	}

	public List<CourseVO> selectMainCourse3() {
		return this.sqlSession.selectList("selectMainCourse03");
	}

	public List<CourseVO> selectMainCourse4() {
		return this.sqlSession.selectList("selectMainCourse04");
	}

	public Integer countBook(CourseExample example) {
		return (Integer) this.sqlSession.selectOne("countBook", example);
	}

	public Integer countMyCourse(CourseExample example) {
		return (Integer) this.sqlSession.selectOne("countMyCourse", example);
	}

	public List<CourseVO> selectMyCourse(CourseExample example) {
		return this.sqlSession.selectList("selectMyCourse", example);
	}

	public Integer countMyReserve(CourseExample example) {
		return (Integer) this.sqlSession.selectOne("countMyReserve", example);
	}

	public List<CourseVO> selectMyReserve(CourseExample example) {
		return this.sqlSession.selectList("selectMyReserve", example);
	}

	public Integer countMyGoods(CourseExample example) {
		return (Integer) this.sqlSession.selectOne("countMyGoods", example);
	}

	/* 마이페이지 교재 구매 내역 */
	public List<CourseVO> selectMyGoods(CourseExample example) {
		return this.sqlSession.selectList("selectMyGoods", example);
	}

	public Integer countMyTest(CourseExample example) {
		return (Integer) this.sqlSession.selectOne("countMyTest", example);
	}

	

	public List<ChapterVO> selMyChapterList(ChapterVO chapterVO) {
		return this.sqlSession.selectList("selMyChapterList", chapterVO);
	}

	public CourseVO selectCourceInfo(CourseExample example) {
		return (CourseVO) this.sqlSession.selectOne("selectLecInfo", example);
	}

	public List<CourseVO> selectBestLec() {
		return this.sqlSession.selectList("selectBestLec");
	}

}
