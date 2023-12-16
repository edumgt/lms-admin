package main.java.app.hgm.chapter;

import org.springframework.web.multipart.MultipartFile;

public class ChapterVO
{
  private String upfile;
  private String upfile_name;
  private String html;
  private String code1;
  private String code2;
  private String code3;
  private String codename;
  private String code;
  private Integer sn;
  private String prv;
  private String memo;
  private String chpimg1;
  private String chpimg2;
  private MultipartFile chpimg1file;
  private MultipartFile chpimg2file;
  private String title;
  private String mp4url;
  private String mp4url2;
  private String apikey;
  private String cosn;
  private String coid;
  private String cotitle;
  private String chaptitle;
  private Integer ord;
  private String ord2;
  private String runtime2;
  private Integer runtime;
  private String typecode;
  private String userid;
  private String leccode;
  private Integer studtime;

  public String getUpfile()
  {
    return this.upfile;
  }

  public void setUpfile(String upfile) {
    this.upfile = upfile;
  }

  public String getUpfile_name() {
    return this.upfile_name;
  }

  public void setUpfile_name(String upfile_name) {
    this.upfile_name = upfile_name;
  }

  public String getHtml() {
    return this.html;
  }

  public void setHtml(String html) {
    this.html = html;
  }

  public String getCode1()
  {
    return this.code1;
  }

  public void setCode1(String code1) {
    this.code1 = code1;
  }

  public String getCode2() {
    return this.code2;
  }

  public void setCode2(String code2) {
    this.code2 = code2;
  }

  public String getCode3() {
    return this.code3;
  }

  public void setCode3(String code3) {
    this.code3 = code3;
  }

  public String getCodename() {
    return this.codename;
  }

  public void setCodename(String codename) {
    this.codename = codename;
  }

  public String getCode() {
    return this.code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getChpimg1()
  {
    return this.chpimg1;
  }

  public void setChpimg1(String chpimg1) {
    this.chpimg1 = chpimg1;
  }

  public String getChpimg2() {
    return this.chpimg2;
  }

  public void setChpimg2(String chpimg2) {
    this.chpimg2 = chpimg2;
  }

  public MultipartFile getChpimg1file() {
    return this.chpimg1file;
  }

  public void setChpimg1file(MultipartFile chpimg1file) {
    this.chpimg1file = chpimg1file;
  }

  public MultipartFile getChpimg2file() {
    return this.chpimg2file;
  }

  public void setChpimg2file(MultipartFile chpimg2file) {
    this.chpimg2file = chpimg2file;
  }

  public String getMemo()
  {
    return this.memo;
  }

  public void setMemo(String memo) {
    this.memo = memo;
  }

  public String getTitle()
  {
    return this.title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getMp4url2()
  {
    return this.mp4url2;
  }

  public void setMp4url2(String mp4url2) {
    this.mp4url2 = mp4url2;
  }

  public String getApikey() {
    return this.apikey;
  }

  public void setApikey(String apikey) {
    this.apikey = apikey;
  }

  public String getMp4url()
  {
    return this.mp4url;
  }

  public void setMp4url(String mp4url) {
    this.mp4url = mp4url;
  }

  public String getPrv() {
    return this.prv;
  }

  public void setPrv(String prv) {
    this.prv = prv;
  }

  public String getCosn()
  {
    return this.cosn;
  }

  public void setCosn(String cosn) {
    this.cosn = cosn;
  }

  public String getOrd2()
  {
    return this.ord2;
  }

  public void setOrd2(String ord2) {
    this.ord2 = ord2;
  }

  public String getRuntime2() {
    return this.runtime2;
  }

  public void setRuntime2(String runtime2) {
    this.runtime2 = runtime2;
  }

  public Integer getSn()
  {
    return this.sn;
  }

  public void setSn(Integer sn) {
    this.sn = sn;
  }

  public String getCoid() {
    return this.coid;
  }

  public void setCoid(String coid) {
    this.coid = coid;
  }

  public String getCotitle() {
    return this.cotitle;
  }

  public void setCotitle(String cotitle) {
    this.cotitle = cotitle;
  }

  public String getChaptitle() {
    return this.chaptitle;
  }

  public void setChaptitle(String chaptitle) {
    this.chaptitle = chaptitle;
  }

  public Integer getOrd() {
    return this.ord;
  }

  public void setOrd(Integer ord) {
    this.ord = ord;
  }

  public Integer getRuntime() {
    return this.runtime;
  }

  public void setRuntime(Integer runtime) {
    this.runtime = runtime;
  }

  public String getTypecode() {
    return this.typecode;
  }

  public void setTypecode(String typecode) {
    this.typecode = typecode;
  }

  public String toString()
  {
    return "ChapterVO [sn=" + this.sn + ", coid=" + this.coid + ", cotitle=" + this.cotitle + ", chaptitle=" + this.chaptitle + ", ord=" + this.ord + ", runtime=" + this.runtime + ", typecode=" + this.typecode + "]/n";
  }

  public String getUserid()
  {
    return this.userid;
  }

  public void setUserid(String userid) {
    this.userid = userid;
  }

  public String getLeccode() {
    return this.leccode;
  }

  public void setLeccode(String leccode) {
    this.leccode = leccode;
  }

  public Integer getStudtime() {
    return this.studtime;
  }

  public void setStudtime(Integer studtime) {
    this.studtime = studtime;
  }
}