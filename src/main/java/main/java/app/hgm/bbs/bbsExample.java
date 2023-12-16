package main.java.app.hgm.bbs;

import java.util.ArrayList;
import java.util.List;
import main.java.edumgt.common.util.PageVO;

public class bbsExample extends PageVO
{
  private String code2;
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
  private String wdate2;
  protected String orderByClause;
  protected boolean distinct;
  protected List<Criteria> oredCriteria;

  public String getCode2()
  {
    return this.code2;
  }

  public void setCode2(String code2) {
    this.code2 = code2;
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

  public int getCourseid()
  {
    return this.courseid;
  }

  public void setCourseid(int courseid) {
    this.courseid = courseid;
  }

  public String getImgfile()
  {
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

  public String getUserid()
  {
    return this.userid;
  }

  public void setUserid(String userid) {
    this.userid = userid;
  }

  public String getWdate1()
  {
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

  public bbsExample()
  {
    this.oredCriteria = new ArrayList();
  }

  public void setOrderByClause(String orderByClause)
  {
    this.orderByClause = orderByClause;
  }

  public String getOrderByClause()
  {
    return this.orderByClause;
  }

  public void setDistinct(boolean distinct)
  {
    this.distinct = distinct;
  }

  public boolean isDistinct()
  {
    return this.distinct;
  }

  public List<Criteria> getOredCriteria()
  {
    return this.oredCriteria;
  }

  public void or(Criteria criteria)
  {
    this.oredCriteria.add(criteria);
  }

  public Criteria or()
  {
    Criteria criteria = createCriteriaInternal();
    this.oredCriteria.add(criteria);
    return criteria;
  }

  public Criteria createCriteria()
  {
    Criteria criteria = createCriteriaInternal();
    if (this.oredCriteria.size() == 0) {
      this.oredCriteria.add(criteria);
    }
    return criteria;
  }

  protected Criteria createCriteriaInternal()
  {
    Criteria criteria = new Criteria();
    return criteria;
  }

  public void clear()
  {
    this.oredCriteria.clear();
    this.orderByClause = null;
    this.distinct = false;
  }

  public static class Criteria extends bbsExample.GeneratedCriteria
  {
  }

  public static class Criterion
  {
    private String condition;
    private Object value;
    private Object secondValue;
    private boolean noValue;
    private boolean singleValue;
    private boolean betweenValue;
    private boolean listValue;
    private String typeHandler;

    public String getCondition()
    {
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

    protected Criterion(String condition)
    {
      this.condition = condition;
      this.typeHandler = null;
      this.noValue = true;
    }

    protected Criterion(String condition, Object value, String typeHandler)
    {
      this.condition = condition;
      this.value = value;
      this.typeHandler = typeHandler;
      if ((value instanceof List))
        this.listValue = true;
      else
        this.singleValue = true;
    }

    protected Criterion(String condition, Object value)
    {
      this(condition, value, null);
    }

    protected Criterion(String condition, Object value, Object secondValue, String typeHandler)
    {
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

  protected static abstract class GeneratedCriteria
  {
    protected List<bbsExample.Criterion> criteria;

    protected GeneratedCriteria()
    {
      this.criteria = new ArrayList();
    }

    public boolean isValid() {
      return this.criteria.size() > 0;
    }

    public List<bbsExample.Criterion> getAllCriteria() {
      return this.criteria;
    }

    public List<bbsExample.Criterion> getCriteria() {
      return this.criteria;
    }

    protected void addCriterion(String condition) {
      if (condition == null) {
        throw new RuntimeException("Value for condition cannot be null");
      }
      this.criteria.add(new bbsExample.Criterion(condition));
    }

    protected void addCriterion(String condition, Object value, String property) {
      if (value == null) {
        throw new RuntimeException("Value for " + property + " cannot be null");
      }
      this.criteria.add(new bbsExample.Criterion(condition, value));
    }

    protected void addCriterion(String condition, Object value1, Object value2, String property) {
      if ((value1 == null) || (value2 == null)) {
        throw new RuntimeException("Between values for " + property + " cannot be null");
      }
      this.criteria.add(new bbsExample.Criterion(condition, value1, value2));
    }

    public bbsExample.Criteria andSnIsNull() {
      addCriterion("sn is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnIsNotNull() {
      addCriterion("sn is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnEqualTo(Integer value) {
      addCriterion("sn =", value, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnNotEqualTo(Integer value) {
      addCriterion("sn <>", value, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnGreaterThan(Integer value) {
      addCriterion("sn >", value, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnGreaterThanOrEqualTo(Integer value) {
      addCriterion("sn >=", value, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnLessThan(Integer value) {
      addCriterion("sn <", value, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnLessThanOrEqualTo(Integer value) {
      addCriterion("sn <=", value, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnIn(List<Integer> values) {
      addCriterion("sn in", values, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnNotIn(List<Integer> values) {
      addCriterion("sn not in", values, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnBetween(Integer value1, Integer value2) {
      addCriterion("sn between", value1, value2, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andSnNotBetween(Integer value1, Integer value2) {
      addCriterion("sn not between", value1, value2, "sn");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridIsNull() {
      addCriterion("userid is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridIsNotNull() {
      addCriterion("userid is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridEqualTo(String value) {
      addCriterion("userid =", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridNotEqualTo(String value) {
      addCriterion("userid <>", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridGreaterThan(String value) {
      addCriterion("userid >", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridGreaterThanOrEqualTo(String value) {
      addCriterion("userid >=", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridLessThan(String value) {
      addCriterion("userid <", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridLessThanOrEqualTo(String value) {
      addCriterion("userid <=", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridLike(String value) {
      addCriterion("userid like", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridNotLike(String value) {
      addCriterion("userid not like", value, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridIn(List<String> values) {
      addCriterion("userid in", values, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridNotIn(List<String> values) {
      addCriterion("userid not in", values, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridBetween(String value1, String value2) {
      addCriterion("userid between", value1, value2, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andUseridNotBetween(String value1, String value2) {
      addCriterion("userid not between", value1, value2, "userid");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeIsNull() {
      addCriterion("bbstype is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeIsNotNull() {
      addCriterion("bbstype is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeEqualTo(String value) {
      addCriterion("bbstype =", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeNotEqualTo(String value) {
      addCriterion("bbstype <>", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeGreaterThan(String value) {
      addCriterion("bbstype >", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeGreaterThanOrEqualTo(String value) {
      addCriterion("bbstype >=", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeLessThan(String value) {
      addCriterion("bbstype <", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeLessThanOrEqualTo(String value) {
      addCriterion("bbstype <=", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeLike(String value) {
      addCriterion("bbstype like", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeNotLike(String value) {
      addCriterion("bbstype not like", value, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeIn(List<String> values) {
      addCriterion("bbstype in", values, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeNotIn(List<String> values) {
      addCriterion("bbstype not in", values, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeBetween(String value1, String value2) {
      addCriterion("bbstype between", value1, value2, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andBbstypeNotBetween(String value1, String value2) {
      addCriterion("bbstype not between", value1, value2, "bbstype");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleIsNull() {
      addCriterion("title is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleIsNotNull() {
      addCriterion("title is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleEqualTo(String value) {
      addCriterion("title =", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleNotEqualTo(String value) {
      addCriterion("title <>", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleGreaterThan(String value) {
      addCriterion("title >", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleGreaterThanOrEqualTo(String value) {
      addCriterion("title >=", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleLessThan(String value) {
      addCriterion("title <", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleLessThanOrEqualTo(String value) {
      addCriterion("title <=", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleLike(String value) {
      addCriterion("title like", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleNotLike(String value) {
      addCriterion("title not like", value, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleIn(List<String> values) {
      addCriterion("title in", values, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleNotIn(List<String> values) {
      addCriterion("title not in", values, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleBetween(String value1, String value2) {
      addCriterion("title between", value1, value2, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andTitleNotBetween(String value1, String value2) {
      addCriterion("title not between", value1, value2, "title");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1IsNull() {
      addCriterion("memo1 is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1IsNotNull() {
      addCriterion("memo1 is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1EqualTo(String value) {
      addCriterion("memo1 =", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1NotEqualTo(String value) {
      addCriterion("memo1 <>", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1GreaterThan(String value) {
      addCriterion("memo1 >", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1GreaterThanOrEqualTo(String value) {
      addCriterion("memo1 >=", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1LessThan(String value) {
      addCriterion("memo1 <", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1LessThanOrEqualTo(String value) {
      addCriterion("memo1 <=", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1Like(String value) {
      addCriterion("memo1 like", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1NotLike(String value) {
      addCriterion("memo1 not like", value, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1In(List<String> values) {
      addCriterion("memo1 in", values, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1NotIn(List<String> values) {
      addCriterion("memo1 not in", values, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1Between(String value1, String value2) {
      addCriterion("memo1 between", value1, value2, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andMemo1NotBetween(String value1, String value2) {
      addCriterion("memo1 not between", value1, value2, "memo1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntIsNull() {
      addCriterion("cnt is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntIsNotNull() {
      addCriterion("cnt is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntEqualTo(Integer value) {
      addCriterion("cnt =", value, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntNotEqualTo(Integer value) {
      addCriterion("cnt <>", value, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntGreaterThan(Integer value) {
      addCriterion("cnt >", value, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntGreaterThanOrEqualTo(Integer value) {
      addCriterion("cnt >=", value, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntLessThan(Integer value) {
      addCriterion("cnt <", value, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntLessThanOrEqualTo(Integer value) {
      addCriterion("cnt <=", value, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntIn(List<Integer> values) {
      addCriterion("cnt in", values, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntNotIn(List<Integer> values) {
      addCriterion("cnt not in", values, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntBetween(Integer value1, Integer value2) {
      addCriterion("cnt between", value1, value2, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andCntNotBetween(Integer value1, Integer value2) {
      addCriterion("cnt not between", value1, value2, "cnt");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1IsNull() {
      addCriterion("afile1 is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1IsNotNull() {
      addCriterion("afile1 is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1EqualTo(String value) {
      addCriterion("afile1 =", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1NotEqualTo(String value) {
      addCriterion("afile1 <>", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1GreaterThan(String value) {
      addCriterion("afile1 >", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1GreaterThanOrEqualTo(String value) {
      addCriterion("afile1 >=", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1LessThan(String value) {
      addCriterion("afile1 <", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1LessThanOrEqualTo(String value) {
      addCriterion("afile1 <=", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1Like(String value) {
      addCriterion("afile1 like", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1NotLike(String value) {
      addCriterion("afile1 not like", value, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1In(List<String> values) {
      addCriterion("afile1 in", values, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1NotIn(List<String> values) {
      addCriterion("afile1 not in", values, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1Between(String value1, String value2) {
      addCriterion("afile1 between", value1, value2, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile1NotBetween(String value1, String value2) {
      addCriterion("afile1 not between", value1, value2, "afile1");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2IsNull() {
      addCriterion("afile2 is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2IsNotNull() {
      addCriterion("afile2 is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2EqualTo(String value) {
      addCriterion("afile2 =", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2NotEqualTo(String value) {
      addCriterion("afile2 <>", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2GreaterThan(String value) {
      addCriterion("afile2 >", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2GreaterThanOrEqualTo(String value) {
      addCriterion("afile2 >=", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2LessThan(String value) {
      addCriterion("afile2 <", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2LessThanOrEqualTo(String value) {
      addCriterion("afile2 <=", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2Like(String value) {
      addCriterion("afile2 like", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2NotLike(String value) {
      addCriterion("afile2 not like", value, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2In(List<String> values) {
      addCriterion("afile2 in", values, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2NotIn(List<String> values) {
      addCriterion("afile2 not in", values, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2Between(String value1, String value2) {
      addCriterion("afile2 between", value1, value2, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andAfile2NotBetween(String value1, String value2) {
      addCriterion("afile2 not between", value1, value2, "afile2");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateIsNull() {
      addCriterion("wdate is null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateIsNotNull() {
      addCriterion("wdate is not null");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateEqualTo(String value) {
      addCriterion("wdate =", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateNotEqualTo(String value) {
      addCriterion("wdate <>", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateGreaterThan(String value) {
      addCriterion("wdate >", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateGreaterThanOrEqualTo(String value) {
      addCriterion("wdate >=", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateLessThan(String value) {
      addCriterion("wdate <", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateLessThanOrEqualTo(String value) {
      addCriterion("wdate <=", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateLike(String value) {
      addCriterion("wdate like", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateNotLike(String value) {
      addCriterion("wdate not like", value, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateIn(List<String> values) {
      addCriterion("wdate in", values, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateNotIn(List<String> values) {
      addCriterion("wdate not in", values, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateBetween(String value1, String value2) {
      addCriterion("wdate between", value1, value2, "wdate");
      return (bbsExample.Criteria)this;
    }

    public bbsExample.Criteria andWdateNotBetween(String value1, String value2) {
      addCriterion("wdate not between", value1, value2, "wdate");
      return (bbsExample.Criteria)this;
    }
  }
}