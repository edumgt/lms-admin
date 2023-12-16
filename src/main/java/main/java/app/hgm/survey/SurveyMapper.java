package main.java.app.hgm.survey;



import java.util.List;

public interface SurveyMapper {
  List<Survey> getSurveyList(SurveyExample paramSurveyExample);
  
  Integer countBySvtype(SurveyExample paramSurveyExample);
  
  Survey getSurvey(Integer paramInteger);
  
  Integer updateSurveyBySn(Survey paramSurvey);
  
  Integer insertSurvey(Survey paramSurvey);
  
  Integer deleteSurvey(Integer paramInteger);
  
  List<Survey> getAllSurveyList();
}
