package com.kheng.kr;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public class bunbanVO {
	
	private String sn;
	public String getSn() {
		return sn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public String getBbstype() {
		return bbstype;
	}

	public void setBbstype(String bbstype) {
		this.bbstype = bbstype;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getMemo1() {
		return memo1;
	}

	public void setMemo1(String memo1) {
		this.memo1 = memo1;
	}

	public String getWdate() {
		return wdate;
	}

	public void setWdate(String wdate) {
		this.wdate = wdate;
	}

	private String bbstype;
	private String title;
	private String memo1;
	private String wdate;

	private String lecname;

	private String type;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getIdx() {
		return idx;
	}

	public void setIdx(String idx) {
		this.idx = idx;
	}

	private String idx;

	private String leccode;

	public String getLeccode() {
		return leccode;
	}

	public void setLeccode(String leccode) {
		this.leccode = leccode;
	}

	public String getLecname() {
		return lecname;
	}

	public void setLecname(String lecname) {
		this.lecname = lecname;
	}

	private String yyyy;

	public String getYyyy() {
		return yyyy;
	}

	public void setYyyy(String yyyy) {
		this.yyyy = yyyy;
	}

	public String getMm() {
		return mm;
	}

	public void setMm(String mm) {
		this.mm = mm;
	}

	public String getDd() {
		return dd;
	}

	public void setDd(String dd) {
		this.dd = dd;
	}

	private String mm;
	private String dd;

	private String skin;

	public String getSkin() {
		return skin;
	}

	public void setSkin(String skin) {
		this.skin = skin;
	}

	public String getAgreement() {
		return agreement;
	}

	public void setAgreement(String agreement) {
		this.agreement = agreement;
	}

	private String agreement;

	private String name;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAddinfo3() {
		return addinfo3;
	}

	public void setAddinfo3(String addinfo3) {
		this.addinfo3 = addinfo3;
	}

	public String getAddinfo4() {
		return addinfo4;
	}

	public void setAddinfo4(String addinfo4) {
		this.addinfo4 = addinfo4;
	}

	public String getAddinfo5() {
		return addinfo5;
	}

	public void setAddinfo5(String addinfo5) {
		this.addinfo5 = addinfo5;
	}

	private String addinfo3;
	private String addinfo4;
	private String addinfo5;

	private String cu_no = "";

	public String getCu_no() {
		return cu_no;
	}

	public void setCu_no(String cu_no) {
		this.cu_no = cu_no;
	}

	public String getCu_kind() {
		return cu_kind;
	}

	public void setCu_kind(String cu_kind) {
		this.cu_kind = cu_kind;
	}

	public String getCu_category() {
		return cu_category;
	}

	public void setCu_category(String cu_category) {
		this.cu_category = cu_category;
	}

	public String getCu_subject() {
		return cu_subject;
	}

	public void setCu_subject(String cu_subject) {
		this.cu_subject = cu_subject;
	}

	public String getCu_number() {
		return cu_number;
	}

	public void setCu_number(String cu_number) {
		this.cu_number = cu_number;
	}

	public String getCu_status() {
		return cu_status;
	}

	public void setCu_status(String cu_status) {
		this.cu_status = cu_status;
	}

	public String getCu_memo() {
		return cu_memo;
	}

	public void setCu_memo(String cu_memo) {
		this.cu_memo = cu_memo;
	}

	public String getCu_use_day() {
		return cu_use_day;
	}

	public void setCu_use_day(String cu_use_day) {
		this.cu_use_day = cu_use_day;
	}

	public String getCu_use_time() {
		return cu_use_time;
	}

	public void setCu_use_time(String cu_use_time) {
		this.cu_use_time = cu_use_time;
	}

	public String getCu_opt1() {
		return cu_opt1;
	}

	public void setCu_opt1(String cu_opt1) {
		this.cu_opt1 = cu_opt1;
	}

	public String getCu_opt2() {
		return cu_opt2;
	}

	public void setCu_opt2(String cu_opt2) {
		this.cu_opt2 = cu_opt2;
	}

	public String getCu_opt3() {
		return cu_opt3;
	}

	public void setCu_opt3(String cu_opt3) {
		this.cu_opt3 = cu_opt3;
	}

	public String getCu_opt4() {
		return cu_opt4;
	}

	public void setCu_opt4(String cu_opt4) {
		this.cu_opt4 = cu_opt4;
	}

	public String getCu_opt5() {
		return cu_opt5;
	}

	public void setCu_opt5(String cu_opt5) {
		this.cu_opt5 = cu_opt5;
	}

	public String getCu_explan() {
		return cu_explan;
	}

	public void setCu_explan(String cu_explan) {
		this.cu_explan = cu_explan;
	}

	public String getCu_datetime() {
		return cu_datetime;
	}

	public void setCu_datetime(String cu_datetime) {
		this.cu_datetime = cu_datetime;
	}

	public String getC_no() {
		return c_no;
	}

	public void setC_no(String c_no) {
		this.c_no = c_no;
	}

	public String getC_id() {
		return c_id;
	}

	public void setC_id(String c_id) {
		this.c_id = c_id;
	}

	public String getC_number() {
		return c_number;
	}

	public void setC_number(String c_number) {
		this.c_number = c_number;
	}

	public String getC_datetime() {
		return c_datetime;
	}

	public void setC_datetime(String c_datetime) {
		this.c_datetime = c_datetime;
	}

	public String getC_price() {
		return c_price;
	}

	public void setC_price(String c_price) {
		this.c_price = c_price;
	}

	public String getC_price2() {
		return c_price2;
	}

	public void setC_price2(String c_price2) {
		this.c_price2 = c_price2;
	}

	public String getC_code() {
		return c_code;
	}

	public void setC_code(String c_code) {
		this.c_code = c_code;
	}

	public String getC_pcode() {
		return c_pcode;
	}

	public void setC_pcode(String c_pcode) {
		this.c_pcode = c_pcode;
	}

	public String getC_check() {
		return c_check;
	}

	public void setC_check(String c_check) {
		this.c_check = c_check;
	}

	public String getC_use() {
		return c_use;
	}

	public void setC_use(String c_use) {
		this.c_use = c_use;
	}

	public String getP_num() {
		return p_num;
	}

	public void setP_num(String p_num) {
		this.p_num = p_num;
	}

	public String getD_code() {
		return d_code;
	}

	public void setD_code(String d_code) {
		this.d_code = d_code;
	}

	private String cu_kind = "";
	private String cu_category = "";
	private String cu_subject = "";
	private String cu_number = "";
	private String cu_status = "";
	private String cu_memo = "";
	private String cu_use_day = "";
	private String cu_use_time = "";

	private String cu_opt1;

	private String cu_opt2 = "";
	private String cu_opt3 = "";
	private String cu_opt4;

	private String cu_opt5;

	private String cu_explan = "";
	private String cu_datetime = "";

	private String c_no = "";
	private String c_id = "";
	private String c_number = "";
	private String c_datetime = "";
	private String c_price = "";
	private String c_price2 = "";
	private String c_code = "";
	private String c_pcode = "";
	private String c_check = "";
	private String c_use = "";
	private String p_num = "";
	private String d_code = "";

	private List<MultipartFile> uploadfile;

	public List<MultipartFile> getUploadfile() {
		return uploadfile;
	}

	public void setUploadfile(List<MultipartFile> uploadfile) {
		this.uploadfile = uploadfile;
	}

	private String filecnt;

	public String getFilecnt() {
		return filecnt;
	}

	public void setFilecnt(String filecnt) {
		this.filecnt = filecnt;
	}

	private String id = "";

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getLcode() {
		return lcode;
	}

	public void setLcode(String lcode) {
		this.lcode = lcode;
	}

	public String getNum() {
		return num;
	}

	public void setNum(String num) {
		this.num = num;
	}

	public String getNcode() {
		return ncode;
	}

	public void setNcode(String ncode) {
		this.ncode = ncode;
	}

	public String getLtitle() {
		return ltitle;
	}

	public void setLtitle(String ltitle) {
		this.ltitle = ltitle;
	}

	public String getLtcode() {
		return ltcode;
	}

	public void setLtcode(String ltcode) {
		this.ltcode = ltcode;
	}

	public String getOk() {
		return ok;
	}

	public void setOk(String ok) {
		this.ok = ok;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getHints() {
		return hints;
	}

	public void setHints(String hints) {
		this.hints = hints;
	}

	public String getHi1() {
		return hi1;
	}

	public void setHi1(String hi1) {
		this.hi1 = hi1;
	}

	public String getHi2() {
		return hi2;
	}

	public void setHi2(String hi2) {
		this.hi2 = hi2;
	}

	public String getHi3() {
		return hi3;
	}

	public void setHi3(String hi3) {
		this.hi3 = hi3;
	}

	public String getHi4() {
		return hi4;
	}

	public void setHi4(String hi4) {
		this.hi4 = hi4;
	}

	public String getHi5() {
		return hi5;
	}

	public void setHi5(String hi5) {
		this.hi5 = hi5;
	}

	public String getDifficulty() {
		return difficulty;
	}

	public void setDifficulty(String difficulty) {
		this.difficulty = difficulty;
	}

	public String getDecide() {
		return decide;
	}

	public void setDecide(String decide) {
		this.decide = decide;
	}

	public String getSetp() {
		return setp;
	}

	public void setSetp(String setp) {
		this.setp = setp;
	}

	private String lcode = "";
	private String num = "";
	private String ncode = "";
	private String ltitle = "";
	private String ltcode = "";
	private String ok = "";
	private String memo = "";
	private String hints = "";
	private String hi1 = "";
	private String hi2 = "";
	private String hi3 = "";
	private String hi4 = "";
	private String hi5 = "";
	private String difficulty = "";
	private String decide = "";
	private String setp = "";

}
