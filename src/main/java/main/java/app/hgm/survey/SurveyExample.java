package main.java.app.hgm.survey;


import java.util.ArrayList;
import java.util.List;
import main.java.edumgt.common.util.PageVO;

public class SurveyExample extends PageVO {
  private String svtype;
  
  private String catcode;
  
  private String testcode;
  
  private String idx;
  
  private String prdcode;
  
  private String tidx;
  
  private String leccode;
  
  private String code;
  
  private String catname;
  
  private String prino;
  
  private String grpno;
  
  private String depno;
  
  private String star;
  
  private String memid;
  
  private String memgrp;
  
  private String name;
  
  private String email;
  
  private String subject;
  
  private String content;
  
  private int courseid;
  
  private String imgfile;
  
  private String title;
  
  private String userid;
  
  private String memo1;
  
  private String wdate1;
  
  private String searchKey;
  
  private String oderby;
  
  private String wdate2;
  
  protected String orderByClause;
  
  protected boolean distinct;
  
  protected List<Criteria> oredCriteria;
  
  public String getSvtype() {
    return this.svtype;
  }
  
  public void setSvtype(String svtype) {
    this.svtype = svtype;
  }
  
  public String getCatcode() {
    return this.catcode;
  }
  
  public void setCatcode(String catcode) {
    this.catcode = catcode;
  }
  
  public String getTestcode() {
    return this.testcode;
  }
  
  public void setTestcode(String testcode) {
    this.testcode = testcode;
  }
  
  public String getIdx() {
    return this.idx;
  }
  
  public void setIdx(String idx) {
    this.idx = idx;
  }
  
  public String getPrdcode() {
    return this.prdcode;
  }
  
  public void setPrdcode(String prdcode) {
    this.prdcode = prdcode;
  }
  
  public String getTidx() {
    return this.tidx;
  }
  
  public void setTidx(String tidx) {
    this.tidx = tidx;
  }
  
  public String getLeccode() {
    return this.leccode;
  }
  
  public void setLeccode(String leccode) {
    this.leccode = leccode;
  }
  
  public String getCode() {
    return this.code;
  }
  
  public void setCode(String code) {
    this.code = code;
  }
  
  public String getCatname() {
    return this.catname;
  }
  
  public void setCatname(String catname) {
    this.catname = catname;
  }
  
  public String getPrino() {
    return this.prino;
  }
  
  public void setPrino(String prino) {
    this.prino = prino;
  }
  
  public String getGrpno() {
    return this.grpno;
  }
  
  public void setGrpno(String grpno) {
    this.grpno = grpno;
  }
  
  public String getDepno() {
    return this.depno;
  }
  
  public void setDepno(String depno) {
    this.depno = depno;
  }
  
  public String getStar() {
    return this.star;
  }
  
  public void setStar(String star) {
    this.star = star;
  }
  
  public String getMemid() {
    return this.memid;
  }
  
  public void setMemid(String memid) {
    this.memid = memid;
  }
  
  public String getMemgrp() {
    return this.memgrp;
  }
  
  public void setMemgrp(String memgrp) {
    this.memgrp = memgrp;
  }
  
  public String getName() {
    return this.name;
  }
  
  public void setName(String name) {
    this.name = name;
  }
  
  public String getEmail() {
    return this.email;
  }
  
  public void setEmail(String email) {
    this.email = email;
  }
  
  public String getSubject() {
    return this.subject;
  }
  
  public void setSubject(String subject) {
    this.subject = subject;
  }
  
  public String getContent() {
    return this.content;
  }
  
  public void setContent(String content) {
    this.content = content;
  }
  
  public void setOredCriteria(List<Criteria> oredCriteria) {
    this.oredCriteria = oredCriteria;
  }
  
  public int getCourseid() {
    return this.courseid;
  }
  
  public void setCourseid(int courseid) {
    this.courseid = courseid;
  }
  
  public String getImgfile() {
    return this.imgfile;
  }
  
  public void setImgfile(String imgfile) {
    this.imgfile = imgfile;
  }
  
  public String getTitle() {
    return this.title;
  }
  
  public void setTitle(String title) {
    this.title = title;
  }
  
  public String getMemo1() {
    return this.memo1;
  }
  
  public void setMemo1(String memo1) {
    this.memo1 = memo1;
  }
  
  public String getUserid() {
    return this.userid;
  }
  
  public void setUserid(String userid) {
    this.userid = userid;
  }
  
  public String getWdate1() {
    return this.wdate1;
  }
  
  public void setWdate1(String wdate1) {
    this.wdate1 = wdate1;
  }
  
  public String getWdate2() {
    return this.wdate2;
  }
  
  public void setWdate2(String wdate2) {
    this.wdate2 = wdate2;
  }
  
  public String getSearchKey() {
    return this.searchKey;
  }
  
  public void setSearchKey(String searchKey) {
    this.searchKey = searchKey;
  }
  
  public String getOderby() {
    return this.oderby;
  }
  
  public void setOderby(String oderby) {
    this.oderby = oderby;
  }
  
  public void setOrderByClause(String orderByClause) {
    this.orderByClause = orderByClause;
  }
  
  public String getOrderByClause() {
    return this.orderByClause;
  }
  
  public void setDistinct(boolean distinct) {
    this.distinct = distinct;
  }
  
  public boolean isDistinct() {
    return this.distinct;
  }
  
  public List<Criteria> getOredCriteria() {
    return this.oredCriteria;
  }
  
  public void or(Criteria criteria) {
    this.oredCriteria.add(criteria);
  }
  
  public Criteria or() {
    Criteria criteria = createCriteriaInternal();
    this.oredCriteria.add(criteria);
    return criteria;
  }
  
  public Criteria createCriteria() {
    Criteria criteria = createCriteriaInternal();
    if (this.oredCriteria.size() == 0)
      this.oredCriteria.add(criteria); 
    return criteria;
  }
  
  protected Criteria createCriteriaInternal() {
    Criteria criteria = new Criteria();
    return criteria;
  }
  
  public void clear() {
    this.oredCriteria.clear();
    this.orderByClause = null;
    this.distinct = false;
  }
  
  protected static abstract class GeneratedCriteria {
    protected List<SurveyExample.Criterion> criteria = new ArrayList<>();
    
    public boolean isValid() {
      return (this.criteria.size() > 0);
    }
    
    public List<SurveyExample.Criterion> getAllCriteria() {
      return this.criteria;
    }
    
    public List<SurveyExample.Criterion> getCriteria() {
      return this.criteria;
    }
    
    protected void addCriterion(String condition) {
      if (condition == null)
        throw new RuntimeException("Value for condition cannot be null"); 
      this.criteria.add(new SurveyExample.Criterion(condition));
    }
    
    protected void addCriterion(String condition, Object value, String property) {
      if (value == null)
        throw new RuntimeException("Value for " + property + " cannot be null"); 
      this.criteria.add(new SurveyExample.Criterion(condition, value));
    }
    
    protected void addCriterion(String condition, Object value1, Object value2, String property) {
      if (value1 == null || value2 == null)
        throw new RuntimeException("Between values for " + property + " cannot be null"); 
      this.criteria.add(new SurveyExample.Criterion(condition, value1, value2));
    }
    
    public SurveyExample.Criteria andSnIsNull() {
      addCriterion("sn is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnIsNotNull() {
      addCriterion("sn is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnEqualTo(Integer value) {
      addCriterion("sn =", value, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnNotEqualTo(Integer value) {
      addCriterion("sn <>", value, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnGreaterThan(Integer value) {
      addCriterion("sn >", value, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnGreaterThanOrEqualTo(Integer value) {
      addCriterion("sn >=", value, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnLessThan(Integer value) {
      addCriterion("sn <", value, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnLessThanOrEqualTo(Integer value) {
      addCriterion("sn <=", value, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnIn(List<Integer> values) {
      addCriterion("sn in", values, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnNotIn(List<Integer> values) {
      addCriterion("sn not in", values, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnBetween(Integer value1, Integer value2) {
      addCriterion("sn between", value1, value2, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andSnNotBetween(Integer value1, Integer value2) {
      addCriterion("sn not between", value1, value2, "sn");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridIsNull() {
      addCriterion("userid is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridIsNotNull() {
      addCriterion("userid is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridEqualTo(String value) {
      addCriterion("userid =", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridNotEqualTo(String value) {
      addCriterion("userid <>", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridGreaterThan(String value) {
      addCriterion("userid >", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridGreaterThanOrEqualTo(String value) {
      addCriterion("userid >=", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridLessThan(String value) {
      addCriterion("userid <", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridLessThanOrEqualTo(String value) {
      addCriterion("userid <=", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridLike(String value) {
      addCriterion("userid like", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridNotLike(String value) {
      addCriterion("userid not like", value, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridIn(List<String> values) {
      addCriterion("userid in", values, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridNotIn(List<String> values) {
      addCriterion("userid not in", values, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridBetween(String value1, String value2) {
      addCriterion("userid between", value1, value2, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andUseridNotBetween(String value1, String value2) {
      addCriterion("userid not between", value1, value2, "userid");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeIsNull() {
      addCriterion("bbstype is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeIsNotNull() {
      addCriterion("bbstype is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeEqualTo(String value) {
      addCriterion("bbstype =", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeNotEqualTo(String value) {
      addCriterion("bbstype <>", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeGreaterThan(String value) {
      addCriterion("bbstype >", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeGreaterThanOrEqualTo(String value) {
      addCriterion("bbstype >=", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeLessThan(String value) {
      addCriterion("bbstype <", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeLessThanOrEqualTo(String value) {
      addCriterion("bbstype <=", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeLike(String value) {
      addCriterion("bbstype like", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeNotLike(String value) {
      addCriterion("bbstype not like", value, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeIn(List<String> values) {
      addCriterion("bbstype in", values, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeNotIn(List<String> values) {
      addCriterion("bbstype not in", values, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeBetween(String value1, String value2) {
      addCriterion("bbstype between", value1, value2, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andBbstypeNotBetween(String value1, String value2) {
      addCriterion("bbstype not between", value1, value2, "bbstype");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleIsNull() {
      addCriterion("title is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleIsNotNull() {
      addCriterion("title is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleEqualTo(String value) {
      addCriterion("title =", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleNotEqualTo(String value) {
      addCriterion("title <>", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleGreaterThan(String value) {
      addCriterion("title >", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleGreaterThanOrEqualTo(String value) {
      addCriterion("title >=", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleLessThan(String value) {
      addCriterion("title <", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleLessThanOrEqualTo(String value) {
      addCriterion("title <=", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleLike(String value) {
      addCriterion("title like", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleNotLike(String value) {
      addCriterion("title not like", value, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleIn(List<String> values) {
      addCriterion("title in", values, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleNotIn(List<String> values) {
      addCriterion("title not in", values, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleBetween(String value1, String value2) {
      addCriterion("title between", value1, value2, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andTitleNotBetween(String value1, String value2) {
      addCriterion("title not between", value1, value2, "title");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1IsNull() {
      addCriterion("memo1 is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1IsNotNull() {
      addCriterion("memo1 is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1EqualTo(String value) {
      addCriterion("memo1 =", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1NotEqualTo(String value) {
      addCriterion("memo1 <>", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1GreaterThan(String value) {
      addCriterion("memo1 >", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1GreaterThanOrEqualTo(String value) {
      addCriterion("memo1 >=", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1LessThan(String value) {
      addCriterion("memo1 <", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1LessThanOrEqualTo(String value) {
      addCriterion("memo1 <=", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1Like(String value) {
      addCriterion("memo1 like", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1NotLike(String value) {
      addCriterion("memo1 not like", value, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1In(List<String> values) {
      addCriterion("memo1 in", values, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1NotIn(List<String> values) {
      addCriterion("memo1 not in", values, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1Between(String value1, String value2) {
      addCriterion("memo1 between", value1, value2, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andMemo1NotBetween(String value1, String value2) {
      addCriterion("memo1 not between", value1, value2, "memo1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntIsNull() {
      addCriterion("cnt is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntIsNotNull() {
      addCriterion("cnt is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntEqualTo(Integer value) {
      addCriterion("cnt =", value, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntNotEqualTo(Integer value) {
      addCriterion("cnt <>", value, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntGreaterThan(Integer value) {
      addCriterion("cnt >", value, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntGreaterThanOrEqualTo(Integer value) {
      addCriterion("cnt >=", value, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntLessThan(Integer value) {
      addCriterion("cnt <", value, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntLessThanOrEqualTo(Integer value) {
      addCriterion("cnt <=", value, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntIn(List<Integer> values) {
      addCriterion("cnt in", values, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntNotIn(List<Integer> values) {
      addCriterion("cnt not in", values, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntBetween(Integer value1, Integer value2) {
      addCriterion("cnt between", value1, value2, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andCntNotBetween(Integer value1, Integer value2) {
      addCriterion("cnt not between", value1, value2, "cnt");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1IsNull() {
      addCriterion("afile1 is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1IsNotNull() {
      addCriterion("afile1 is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1EqualTo(String value) {
      addCriterion("afile1 =", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1NotEqualTo(String value) {
      addCriterion("afile1 <>", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1GreaterThan(String value) {
      addCriterion("afile1 >", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1GreaterThanOrEqualTo(String value) {
      addCriterion("afile1 >=", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1LessThan(String value) {
      addCriterion("afile1 <", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1LessThanOrEqualTo(String value) {
      addCriterion("afile1 <=", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1Like(String value) {
      addCriterion("afile1 like", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1NotLike(String value) {
      addCriterion("afile1 not like", value, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1In(List<String> values) {
      addCriterion("afile1 in", values, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1NotIn(List<String> values) {
      addCriterion("afile1 not in", values, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1Between(String value1, String value2) {
      addCriterion("afile1 between", value1, value2, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile1NotBetween(String value1, String value2) {
      addCriterion("afile1 not between", value1, value2, "afile1");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2IsNull() {
      addCriterion("afile2 is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2IsNotNull() {
      addCriterion("afile2 is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2EqualTo(String value) {
      addCriterion("afile2 =", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2NotEqualTo(String value) {
      addCriterion("afile2 <>", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2GreaterThan(String value) {
      addCriterion("afile2 >", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2GreaterThanOrEqualTo(String value) {
      addCriterion("afile2 >=", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2LessThan(String value) {
      addCriterion("afile2 <", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2LessThanOrEqualTo(String value) {
      addCriterion("afile2 <=", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2Like(String value) {
      addCriterion("afile2 like", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2NotLike(String value) {
      addCriterion("afile2 not like", value, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2In(List<String> values) {
      addCriterion("afile2 in", values, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2NotIn(List<String> values) {
      addCriterion("afile2 not in", values, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2Between(String value1, String value2) {
      addCriterion("afile2 between", value1, value2, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andAfile2NotBetween(String value1, String value2) {
      addCriterion("afile2 not between", value1, value2, "afile2");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateIsNull() {
      addCriterion("wdate is null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateIsNotNull() {
      addCriterion("wdate is not null");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateEqualTo(String value) {
      addCriterion("wdate =", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateNotEqualTo(String value) {
      addCriterion("wdate <>", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateGreaterThan(String value) {
      addCriterion("wdate >", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateGreaterThanOrEqualTo(String value) {
      addCriterion("wdate >=", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateLessThan(String value) {
      addCriterion("wdate <", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateLessThanOrEqualTo(String value) {
      addCriterion("wdate <=", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateLike(String value) {
      addCriterion("wdate like", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateNotLike(String value) {
      addCriterion("wdate not like", value, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateIn(List<String> values) {
      addCriterion("wdate in", values, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateNotIn(List<String> values) {
      addCriterion("wdate not in", values, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateBetween(String value1, String value2) {
      addCriterion("wdate between", value1, value2, "wdate");
      return (SurveyExample.Criteria)this;
    }
    
    public SurveyExample.Criteria andWdateNotBetween(String value1, String value2) {
      addCriterion("wdate not between", value1, value2, "wdate");
      return (SurveyExample.Criteria)this;
    }
  }
  
  public static class Criteria extends GeneratedCriteria {}
  
  public static class Criterion {
    private String condition;
    
    private Object value;
    
    private Object secondValue;
    
    private boolean noValue;
    
    private boolean singleValue;
    
    private boolean betweenValue;
    
    private boolean listValue;
    
    private String typeHandler;
    
    public String getCondition() {
      return this.condition;
    }
    
    public Object getValue() {
      return this.value;
    }
    
    public Object getSecondValue() {
      return this.secondValue;
    }
    
    public boolean isNoValue() {
      return this.noValue;
    }
    
    public boolean isSingleValue() {
      return this.singleValue;
    }
    
    public boolean isBetweenValue() {
      return this.betweenValue;
    }
    
    public boolean isListValue() {
      return this.listValue;
    }
    
    public String getTypeHandler() {
      return this.typeHandler;
    }
    
    protected Criterion(String condition) {
      this.condition = condition;
      this.typeHandler = null;
      this.noValue = true;
    }
    
    protected Criterion(String condition, Object value, String typeHandler) {
      this.condition = condition;
      this.value = value;
      this.typeHandler = typeHandler;
      if (value instanceof List) {
        this.listValue = true;
      } else {
        this.singleValue = true;
      } 
    }
    
    protected Criterion(String condition, Object value) {
      this(condition, value, (String)null);
    }
    
    protected Criterion(String condition, Object value, Object secondValue, String typeHandler) {
      this.condition = condition;
      this.value = value;
      this.secondValue = secondValue;
      this.typeHandler = typeHandler;
      this.betweenValue = true;
    }
    
    protected Criterion(String condition, Object value, Object secondValue) {
      this(condition, value, secondValue, null);
    }
  }
}
