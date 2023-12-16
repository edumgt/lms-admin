package main.java.app.hgm.chapter;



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
public class ChapterSvc {
  @Autowired
  private SqlSessionTemplate sqlSession;
  
  @Autowired
  private DataSourceTransactionManager txManager;
  
  public List<ChapterVO> selectAllChapter(ChapterExample example) {
    return this.sqlSession.selectList("selectAllChapter", example);
  }
  
  public ChapterVO selectChapterOne(Integer param) {
    return (ChapterVO)this.sqlSession.selectOne("selectChapterOne", param);
  }
  
  public List<ChapterVO> selListCourseHong2() {
    return this.sqlSession.selectList("selListCourseHong2");
  }
  
  public ChapterVO selCourseTitle(Integer param) {
    return (ChapterVO)this.sqlSession.selectOne("selCourseTitle", param);
  }
  
  public List<ChapterVO> selListCourse() {
    return this.sqlSession.selectList("selListCourseHong");
  }
  
  public List<ChapterVO> selListCourseHong() {
    return this.sqlSession.selectList("selListCourseHong");
  }
  
  public List<ChapterVO> selListPkg2() {
    return this.sqlSession.selectList("selListPkg2");
  }
  
  public Integer countAllChapter(ChapterExample example) {
    return (Integer)this.sqlSession.selectOne("countAllChapter", example);
  }
  
  public ChapterVO selectChapterOneOrd(ChapterVO param) {
    return (ChapterVO)this.sqlSession.selectOne("selectChapterOneOrd", param);
  }
  
  public void insertChapter(ChapterVO param) {
    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
    def.setPropagationBehavior(0);
    TransactionStatus status = this.txManager.getTransaction((TransactionDefinition)def);
    try {
      this.sqlSession.insert("insertChapter", param);
      this.txManager.commit(status);
    } catch (TransactionException ex) {
      this.txManager.rollback(status);
      System.out.println("Chapter " + ex.toString());
    } 
  }
  
  public void updateChapter(ChapterVO param) {
    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
    def.setPropagationBehavior(0);
    TransactionStatus status = this.txManager.getTransaction((TransactionDefinition)def);
    try {
      this.sqlSession.update("updateChapter", param);
      this.txManager.commit(status);
    } catch (TransactionException ex) {
      this.txManager.rollback(status);
      System.out.println("Chapter " + ex.toString());
    } 
  }
  
  public void deleteChapter(ChapterVO param) {
    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
    def.setPropagationBehavior(0);
    TransactionStatus status = this.txManager.getTransaction((TransactionDefinition)def);
    try {
      this.sqlSession.delete("deleteChapter", param);
      this.txManager.commit(status);
    } catch (TransactionException ex) {
      this.txManager.rollback(status);
      System.out.println("Chapter " + ex.toString());
    } 
  }
  
  public Integer selectAquaProgress(AquaVO aquaVO) {
    return (Integer)this.sqlSession.selectOne("selectAquaProgress", aquaVO);
  }
  
  public void updateAquaProgress(AquaVO aquaVO) {
    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
    def.setPropagationBehavior(0);
    TransactionStatus status = this.txManager.getTransaction((TransactionDefinition)def);
    try {
      this.sqlSession.update("updateAquaProgress", aquaVO);
      this.txManager.commit(status);
    } catch (TransactionException ex) {
      this.txManager.rollback(status);
      System.out.println("Chapter " + ex.toString());
    } 
  }
  
  public void insertAquaProgress(AquaVO aquaVO) {
    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
    def.setPropagationBehavior(0);
    TransactionStatus status = this.txManager.getTransaction((TransactionDefinition)def);
    try {
      this.sqlSession.update("insertAquaProgress", aquaVO);
      this.txManager.commit(status);
    } catch (TransactionException ex) {
      this.txManager.rollback(status);
      System.out.println("Chapter " + ex.toString());
    } 
  }
}
