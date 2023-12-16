package com.khsmart.survey;

import org.springframework.web.multipart.MultipartFile;

public class Survey {

	private String prior;
	private String mdate;

	public String getMdate() {
		return mdate;
	}

	public void setMdate(String mdate) {
		this.mdate = mdate;
	}

	public String getPrior() {
		return prior;
	}

	public void setPrior(String prior) {
		this.prior = prior;
	}

	public String getOrdercnt() {
		return ordercnt;
	}

	public void setOrdercnt(String ordercnt) {
		this.ordercnt = ordercnt;
	}

	private String ordercnt;

	private String lectpname;

	public String getLectpname() {
		return lectpname;
	}

	public void setLectpname(String lectpname) {
		this.lectpname = lectpname;
	}

	private String searchkey;

	public String getSearchkey() {
		return searchkey;
	}

	public void setSearchkey(String searchkey) {
		this.searchkey = searchkey;
	}

	private String qcnt;

	public String getQcnt() {
		return qcnt;
	}

	public void setQcnt(String qcnt) {
		this.qcnt = qcnt;
	}

	private MultipartFile cosimg1file;

	public MultipartFile getCosimg1file() {
		return cosimg1file;
	}

	public void setCosimg1file(MultipartFile cosimg1file) {
		this.cosimg1file = cosimg1file;
	}

	public MultipartFile getCosimg2file() {
		return cosimg2file;
	}

	public void setCosimg2file(MultipartFile cosimg2file) {
		this.cosimg2file = cosimg2file;
	}

	private MultipartFile cosimg2file;

	private String testicon;

	public String getTesticon() {
		return testicon;
	}

	public void setTesticon(String testicon) {
		this.testicon = testicon;
	}

	private String content;

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getSellprice() {
		return sellprice;
	}

	public void setSellprice(String sellprice) {
		this.sellprice = sellprice;
	}

	public String getConprice() {
		return conprice;
	}

	public void setConprice(String conprice) {
		this.conprice = conprice;
	}

	private String sellprice;
	private String conprice;

	private String title;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	public String getTime() {
		return time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	private String question;
	private String time;

	private String idx;

	public String getIdx() {
		return idx;
	}

	public void setIdx(String idx) {
		this.idx = idx;
	}

	private String testcode;

	public String getTestcode() {
		return testcode;
	}

	public void setTestcode(String testcode) {
		this.testcode = testcode;
	}

	public String getTestname() {
		return testname;
	}

	public void setTestname(String testname) {
		this.testname = testname;
	}

	public String getShowset() {
		return showset;
	}

	public void setShowset(String showset) {
		this.showset = showset;
	}

	public String getInfo_name1() {
		return info_name1;
	}

	public void setInfo_name1(String info_name1) {
		this.info_name1 = info_name1;
	}

	public String getInfo_value1() {
		return info_value1;
	}

	public void setInfo_value1(String info_value1) {
		this.info_value1 = info_value1;
	}

	public String getWdate() {
		return wdate;
	}

	public void setWdate(String wdate) {
		this.wdate = wdate;
	}

	public String getTestimg_r() {
		return testimg_r;
	}

	public void setTestimg_r(String testimg_r) {
		this.testimg_r = testimg_r;
	}

	public String getTestimg_l1() {
		return testimg_l1;
	}

	public void setTestimg_l1(String testimg_l1) {
		this.testimg_l1 = testimg_l1;
	}

	public String getTestimg_m1() {
		return testimg_m1;
	}

	public void setTestimg_m1(String testimg_m1) {
		this.testimg_m1 = testimg_m1;
	}

	public String getTestimg_s1() {
		return testimg_s1;
	}

	public void setTestimg_s1(String testimg_s1) {
		this.testimg_s1 = testimg_s1;
	}

	private String testname;
	private String showset;
	private String info_name1;
	private String info_value1;
	private String wdate;
	private String testimg_r;
	private String testimg_l1;
	private String testimg_m1;
	private String testimg_s1;

	private Integer sn;
	private String svname;
	private String svmemo;
	private String svtype;
	private String svtypename;
	private String svcnt;

	public Integer getSn() {
		return sn;
	}

	public void setSn(Integer sn) {
		this.sn = sn;
	}

	public String getSvname() {
		return svname;
	}

	public void setSvname(String svname) {
		this.svname = svname;
	}

	public String getSvmemo() {
		return svmemo;
	}

	public void setSvmemo(String svmemo) {
		this.svmemo = svmemo;
	}

	public String getSvtype() {
		return svtype;
	}

	public void setSvtype(String svtype) {
		this.svtype = svtype;
	}

	public String getSvtypename() {
		return svtypename;
	}

	public void setSvtypename(String svtypename) {
		this.svtypename = svtypename;
	}

	public String getSvcnt() {
		return svcnt;
	}

	public void setSvcnt(String svcnt) {
		this.svcnt = svcnt;
	}

	@Override
	public String toString() {
		return "Survey [sn=" + sn + ", svname=" + svname + ", svmemo=" + svmemo + ", svtype=" + svtype + ", svtypename="
				+ svtypename + ", svcnt=" + svcnt + "]\n";
	}

}
