package main.java.app.hgm.survey;


import java.util.List;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SurveySvc implements SurveyMapper {
  @Autowired
  private SqlSessionTemplate sqlSession;
  
  public List<Survey> getSurveyList(SurveyExample example) {
    return this.sqlSession.selectList("getSurveyList", example);
  }
  
  public Survey getSurvey(Integer sn) {
    return (Survey)this.sqlSession.selectOne("getSurvey", sn);
  }
  
  public Integer countBySvtype(SurveyExample example) {
    return (Integer)this.sqlSession.selectOne("countBySvtype", example);
  }
  
  public Integer updateSurveyBySn(Survey survey) {
    return Integer.valueOf(this.sqlSession.update("updateSurveyBySn", survey));
  }
  
  public Integer insertSurvey(Survey survey) {
    return Integer.valueOf(this.sqlSession.insert("insertSurvey", survey));
  }
  
  public Integer deleteSurvey(Integer sn) {
    return Integer.valueOf(this.sqlSession.delete("deleteSurvey", sn));
  }
  
  public List<Survey> getAllSurveyList() {
    return this.sqlSession.selectList("getAllSurveyList");
  }
  
  public List<Survey> selectTest(SurveyExample example) {
    return this.sqlSession.selectList("selectTest", example);
  }
  
  public Integer countTest(SurveyExample example) {
    return (Integer)this.sqlSession.selectOne("countTest", example);
  }
}

