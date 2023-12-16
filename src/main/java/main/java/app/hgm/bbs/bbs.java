package main.java.app.hgm.bbs;

import org.springframework.web.multipart.MultipartFile;

public class bbs
{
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
  private String subject;
  private String content;
  private String username;
  private int courseid;
  private String wdate1;
  private String wdate2;
  private String imgfile;
  private MultipartFile imgfile1;
  private String email;
  private String company;
  private String mobile;
  private String memo2;
  private Integer sn;
  private String userid;
  private String bbstype;
  private String title;
  private String memo1;
  private Integer cnt;
  private String ansyn;
  private String afile1;
  private String afile2;
  private String wdate;

  public String getIdx()
  {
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

  public String getSubject()
  {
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

  public int getCourseid()
  {
    return this.courseid;
  }

  public void setCourseid(int courseid) {
    this.courseid = courseid;
  }

  public String getUsername() {
    return this.username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setImgfile1(MultipartFile imgfile1) {
    this.imgfile1 = imgfile1;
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

  public String getImgfile()
  {
    return this.imgfile;
  }

  public void setImgfile(String imgfile) {
    this.imgfile = imgfile;
  }

  public MultipartFile getImgfile1()
  {
    return this.imgfile1;
  }

  public void setImgfile(MultipartFile imgfile1) {
    this.imgfile1 = imgfile1;
  }

  public String getEmail()
  {
    return this.email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getCompany() {
    return this.company;
  }

  public void setCompany(String company) {
    this.company = company;
  }

  public String getMobile() {
    return this.mobile;
  }

  public void setMobile(String mobile) {
    this.mobile = mobile;
  }

  public String getMemo2() {
    return this.memo2;
  }

  public void setMemo2(String memo2) {
    this.memo2 = memo2;
  }

  public String getAnsyn()
  {
    return this.ansyn;
  }

  public void setAnsyn(String ansyn) {
    this.ansyn = ansyn;
  }

  public Integer getSn()
  {
    return this.sn;
  }

  public void setSn(Integer sn)
  {
    this.sn = sn;
  }

  public String getUserid()
  {
    return this.userid;
  }

  public void setUserid(String userid)
  {
    this.userid = (userid == null ? null : userid.trim());
  }

  public String getBbstype()
  {
    return this.bbstype;
  }

  public void setBbstype(String bbstype)
  {
    this.bbstype = (bbstype == null ? null : bbstype.trim());
  }

  public String getTitle()
  {
    return this.title;
  }

  public void setTitle(String title)
  {
    this.title = (title == null ? null : title.trim());
  }

  public String getMemo1()
  {
    return this.memo1;
  }

  public void setMemo1(String memo1)
  {
    this.memo1 = (memo1 == null ? null : memo1.trim());
  }

  public Integer getCnt()
  {
    return this.cnt;
  }

  public void setCnt(Integer cnt)
  {
    this.cnt = cnt;
  }

  public String getAfile1()
  {
    return this.afile1;
  }

  public void setAfile1(String afile1)
  {
    this.afile1 = (afile1 == null ? null : afile1.trim());
  }

  public String getAfile2()
  {
    return this.afile2;
  }

  public void setAfile2(String afile2)
  {
    this.afile2 = (afile2 == null ? null : afile2.trim());
  }

  public String getWdate()
  {
    return this.wdate;
  }

  public void setWdate(String wdate)
  {
    this.wdate = (wdate == null ? null : wdate.trim());
  }
}
