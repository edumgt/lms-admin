package main.java.app.hgm.bbs;

import java.util.List;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;

@Service
public class BbsSvc implements bbsMapper {

	@Autowired
	private SqlSessionTemplate sqlSession;

	@Autowired
	private DataSourceTransactionManager txManager;

	public List<bbs> selBbsType() {
		return this.sqlSession.selectList("selBbsType");
	}

	public List<bbs> selectByExample(bbsExample example) {
		return this.sqlSession.selectList("selectByExampleBbs", example);
	}

	public List<bbs> selectByMainBbs(String code) {
		return this.sqlSession.selectList("selectByMainBbs", code);
	}

	public int countByExample(bbsExample example) {
		return ((Integer) this.sqlSession.selectOne("countByExampleBbs", example)).intValue();
	}

	public String selectByBbsTitle(bbsExample example) {
		return (String) this.sqlSession.selectOne("selBbsTitle", example);
	}

	/* 홈피 게시물 상세 */
	public bbs selectByPrimaryKey(Integer sn) {
		return (bbs) this.sqlSession.selectOne("selectByPrimaryKeyBbs", sn);
	}

	public int updateByExampleBbs(bbs bbs) {
		if ((bbs.getIdx() != null) && ( !bbs.getIdx().equals(""))) {
			return this.sqlSession.update("updateByExampleBbs", bbs);
		}
		return this.sqlSession.update("updateByExampleBbs", bbs);
	}

	public int countByExample2(bbsExample example) {
		return ((Integer) this.sqlSession.selectOne("countByExampleBbs2", example)).intValue();
	}

	public List<bbs> selectByExample2(bbsExample example) {
		return this.sqlSession.selectList("selectByExampleBbs2", example);
	}

	public List<bbs> selectByReview(bbsExample example) {
		return this.sqlSession.selectList("selectByReview", example);
	}

	public int countByReview(bbsExample example) {
		return ((Integer) this.sqlSession.selectOne("countByReview", example)).intValue();
	}

	public int deleteByExample(bbsExample example) {
		return 0;
	}

	public int deleteByPrimaryKey(Integer sn) {
		return this.sqlSession.delete("deleteByPrimaryKeyBbs", sn);
	}

	public int insert(bbs record) {
		return 0;
	}

	public int insertSelective(bbs record) {
		return 0;
	}

	public bbs selectByPrimaryKey2(Integer sn) {
		return (bbs) this.sqlSession.selectOne("selectByPrimaryKeyBbs2", sn);
	}

	public int updateByExampleSelective(bbs record, bbsExample example) {
		return 0;
	}

	public int updateByExample(bbs record, bbsExample example) {
		return 0;
	}

	public int updateByPrimaryKeySelective(bbs record) {
		return 0;
	}

	public int updateByPrimaryKey(bbs bbs) {
		return 0;
	}

	public int updateByExampleBbs2(bbs bbs) {
		return this.sqlSession.update("updateByExampleBbs2", bbs);
	}
}