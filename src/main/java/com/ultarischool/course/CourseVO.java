package com.ultarischool.course;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ultarischool.cotag.CotagVO;
import com.ultarischool.cotarget.CotargetVO;

public class CourseVO {

	private String cu_use_day;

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

	public String getCu_opt3() {
		return cu_opt3;
	}

	public void setCu_opt3(String cu_opt3) {
		this.cu_opt3 = cu_opt3;
	}

	private String cu_use_time;
	private String cu_opt3;

	private String cu_no;

	public String getCu_no() {
		return cu_no;
	}

	public void setCu_no(String cu_no) {
		this.cu_no = cu_no;
	}

	public String getCu_memo() {
		return cu_memo;
	}

	public void setCu_memo(String cu_memo) {
		this.cu_memo = cu_memo;
	}

	private String cu_memo;

	private String testname;

	public String getTestname() {
		return testname;
	}

	public void setTestname(String testname) {
		this.testname = testname;
	}

	private String info_value6;

	public String getInfo_value6() {
		return info_value6;
	}

	public void setInfo_value6(String info_value6) {
		this.info_value6 = info_value6;
	}

	private String refund;

	public String getRefund() {
		return refund;
	}

	public void setRefund(String refund) {
		this.refund = refund;
	}

	private String prdcode;

	public String getPrdcode() {
		return prdcode;
	}

	public void setPrdcode(String prdcode) {
		this.prdcode = prdcode;
	}

	public String getPrdname() {
		return prdname;
	}

	public void setPrdname(String prdname) {
		this.prdname = prdname;
	}

	private String prdname;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	private String name;

	private String teacheridx;

	public String getTeacheridx() {
		return teacheridx;
	}

	public void setTeacheridx(String teacheridx) {
		this.teacheridx = teacheridx;
	}

	public String getTeacheridx2() {
		return teacheridx2;
	}

	public void setTeacheridx2(String teacheridx2) {
		this.teacheridx2 = teacheridx2;
	}

	public String getTerm() {
		return term;
	}

	public void setTerm(String term) {
		this.term = term;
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

	public String getTtname1() {
		return ttname1;
	}

	public void setTtname1(String ttname1) {
		this.ttname1 = ttname1;
	}

	public String getTtname2() {
		return ttname2;
	}

	public void setTtname2(String ttname2) {
		this.ttname2 = ttname2;
	}

	public String getNewsign() {
		return newsign;
	}

	public void setNewsign(String newsign) {
		this.newsign = newsign;
	}

	public String getBest() {
		return best;
	}

	public void setBest(String best) {
		this.best = best;
	}

	public String getPopular() {
		return popular;
	}

	public void setPopular(String popular) {
		this.popular = popular;
	}

	public String getRecom() {
		return recom;
	}

	public void setRecom(String recom) {
		this.recom = recom;
	}

	public String getSale() {
		return sale;
	}

	public void setSale(String sale) {
		this.sale = sale;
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

	public String getInfo_name2() {
		return info_name2;
	}

	public void setInfo_name2(String info_name2) {
		this.info_name2 = info_name2;
	}

	public String getInfo_value2() {
		return info_value2;
	}

	public void setInfo_value2(String info_value2) {
		this.info_value2 = info_value2;
	}

	public String getInfo_name3() {
		return info_name3;
	}

	public void setInfo_name3(String info_name3) {
		this.info_name3 = info_name3;
	}

	public String getInfo_value3() {
		return info_value3;
	}

	public void setInfo_value3(String info_value3) {
		this.info_value3 = info_value3;
	}

	public String getInfo_name4() {
		return info_name4;
	}

	public void setInfo_name4(String info_name4) {
		this.info_name4 = info_name4;
	}

	public String getInfo_value4() {
		return info_value4;
	}

	public void setInfo_value4(String info_value4) {
		this.info_value4 = info_value4;
	}

	public String getInfo_name5() {
		return info_name5;
	}

	public void setInfo_name5(String info_name5) {
		this.info_name5 = info_name5;
	}

	public String getInfo_value5() {
		return info_value5;
	}

	public void setInfo_value5(String info_value5) {
		this.info_value5 = info_value5;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getLec_book() {
		return lec_book;
	}

	public void setLec_book(String lec_book) {
		this.lec_book = lec_book;
	}

	private String teacheridx2;

	private String term;

	private String info_use;

	public String getInfo_use() {
		return info_use;
	}

	public void setInfo_use(String info_use) {
		this.info_use = info_use;
	}

	private String sellprice;
	private String conprice;
	private String ttname1;
	private String ttname2;

	private String newsign;
	private String best;
	private String popular;
	private String recom;
	private String sale;

	private String info_name1;
	private String info_value1;
	private String info_name2;
	private String info_value2;
	private String info_name3;
	private String info_value3;
	private String info_name4;
	private String info_value4;
	private String info_name5;
	private String info_value5;

	private String content;
	private String lec_book;

	private String type;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getMemid() {
		return memid;
	}

	public void setMemid(String memid) {
		this.memid = memid;
	}

	public String getMidx() {
		return midx;
	}

	public void setMidx(String midx) {
		this.midx = midx;
	}

	public String getTotal() {
		return total;
	}

	public void setTotal(String total) {
		this.total = total;
	}

	public String getMovname() {
		return movname;
	}

	public void setMovname(String movname) {
		this.movname = movname;
	}

	private String memid;

	private String midx;
	private String total;

	private String movname;

	private String play;

	public String getPlay() {
		return play;
	}

	public void setPlay(String play) {
		this.play = play;
	}

	private String catname;

	public String getCatname() {
		return catname;
	}

	public void setCatname(String catname) {
		this.catname = catname;
	}

	public String getCatcode() {
		return catcode;
	}

	public void setCatcode(String catcode) {
		this.catcode = catcode;
	}

	private String catcode;

	private String status;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCancelmsg() {
		return cancelmsg;
	}

	public void setCancelmsg(String cancelmsg) {
		this.cancelmsg = cancelmsg;
	}

	public String getOrder_date() {
		return order_date;
	}

	public void setOrder_date(String order_date) {
		this.order_date = order_date;
	}

	public String getPay_date() {
		return pay_date;
	}

	public void setPay_date(String pay_date) {
		this.pay_date = pay_date;
	}

	public String getCancel_date() {
		return cancel_date;
	}

	public void setCancel_date(String cancel_date) {
		this.cancel_date = cancel_date;
	}

	private String cancelmsg;
	private String order_date;
	private String pay_date;
	private String cancel_date;

	private String ordercnt;

	private String lecimg_s5;

	public String getLecimg_s5() {
		return lecimg_s5;
	}

	public void setLecimg_s5(String lecimg_s5) {
		this.lecimg_s5 = lecimg_s5;
	}

	public String getOrdercnt() {
		return ordercnt;
	}

	public void setOrdercnt(String ordercnt) {
		this.ordercnt = ordercnt;
	}

	public String getLecimg_l1() {
		return lecimg_l1;
	}

	public void setLecimg_l1(String lecimg_l1) {
		this.lecimg_l1 = lecimg_l1;
	}

	public String getLecimg_m1() {
		return lecimg_m1;
	}

	public void setLecimg_m1(String lecimg_m1) {
		this.lecimg_m1 = lecimg_m1;
	}

	public String getLecimg_s1() {
		return lecimg_s1;
	}

	public void setLecimg_s1(String lecimg_s1) {
		this.lecimg_s1 = lecimg_s1;
	}

	private String lecimg_l1;
	private String lecimg_m1;
	private String lecimg_s1;

	private String lecimg_r;

	public String getLecimg_r() {
		return lecimg_r;
	}

	public void setLecimg_r(String lecimg_r) {
		this.lecimg_r = lecimg_r;
	}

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

	public String getPcode() {
		return pcode;
	}

	public void setPcode(String pcode) {
		this.pcode = pcode;
	}

	public String getCnt() {
		return cnt;
	}

	public void setCnt(String cnt) {
		this.cnt = cnt;
	}

	private String lecname;
	private String pcode;
	private String cnt;

	public String getAttcode() {
		return attcode;
	}

	public void setAttcode(String attcode) {
		this.attcode = attcode;
	}

	private String attcode;

	private String vtype;

	public String getVtype() {
		return vtype;
	}

	public void setVtype(String vtype) {
		this.vtype = vtype;
	}

	private String mdate;

	private String strprice;

	public String getStrprice() {
		return strprice;
	}

	public void setStrprice(String strprice) {
		this.strprice = strprice;
	}

	public String getMdate() {
		return mdate;
	}

	public void setMdate(String mdate) {
		this.mdate = mdate;
	}

	private String pkgstcnt;

	public String getPkgstcnt() {
		return pkgstcnt;
	}

	public void setPkgstcnt(String pkgstcnt) {
		this.pkgstcnt = pkgstcnt;
	}

	private String reprice;

	private String milejum;

	public String getMilejum() {
		return milejum;
	}

	public void setMilejum(String milejum) {
		this.milejum = milejum;
	}

	public String getReprice() {
		return reprice;
	}

	public void setReprice(String reprice) {
		this.reprice = reprice;
	}

	private String suryo;

	public String getSuryo() {
		return suryo;
	}

	public void setSuryo(String suryo) {
		this.suryo = suryo;
	}

	public String getSuryocode() {
		return suryocode;
	}

	public void setSuryocode(String suryocode) {
		this.suryocode = suryocode;
	}

	public String getSuryodate() {
		return suryodate;
	}

	public void setSuryodate(String suryodate) {
		this.suryodate = suryodate;
	}

	private String suryocode;
	private String suryodate;

	private MultipartFile img1file;

	public MultipartFile getImg1file() {
		return img1file;
	}

	public void setImg1file(MultipartFile img1file) {
		this.img1file = img1file;
	}

	public MultipartFile getImg2file() {
		return img2file;
	}

	public void setImg2file(MultipartFile img2file) {
		this.img2file = img2file;
	}

	public MultipartFile getImg3file() {
		return img3file;
	}

	public void setImg3file(MultipartFile img3file) {
		this.img3file = img3file;
	}

	private MultipartFile img2file;
	private MultipartFile img3file;

	private MultipartFile img4file;

	public MultipartFile getImg4file() {
		return img4file;
	}

	public void setImg4file(MultipartFile img4file) {
		this.img4file = img4file;
	}

	private String img1;
	private String reason;

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getDiff() {
		return diff;
	}

	public void setDiff(String diff) {
		this.diff = diff;
	}

	private String diff;

	private Integer pkgusersn;

	public Integer getPkgusersn() {
		return pkgusersn;
	}

	public void setPkgusersn(Integer pkgusersn) {
		this.pkgusersn = pkgusersn;
	}

	private String dcr;

	private String elsname;

	public String getElsname() {
		return elsname;
	}

	public void setElsname(String elsname) {
		this.elsname = elsname;
	}

	private String adminid;

	public String getAdminid() {
		return adminid;
	}

	public void setAdminid(String adminid) {
		this.adminid = adminid;
	}

	private Integer cmbid2;

	public Integer getCmbid2() {
		return cmbid2;
	}

	public void setCmbid2(Integer cmbid2) {
		this.cmbid2 = cmbid2;
	}

	private String openstatus;

	public String getOpenstatus() {
		return openstatus;
	}

	public void setOpenstatus(String openstatus) {
		this.openstatus = openstatus;
	}

	public String getDcr() {
		return dcr;
	}

	public void setDcr(String dcr) {
		this.dcr = dcr;
	}

	private String mp4url;

	public String getMp4url() {
		return mp4url;
	}

	public void setMp4url(String mp4url) {
		this.mp4url = mp4url;
	}

	private Integer pkgcosn;

	public Integer getPkgcosn() {
		return pkgcosn;
	}

	public void setPkgcosn(Integer pkgcosn) {
		this.pkgcosn = pkgcosn;
	}

	private Integer cosid2;

	public Integer getCosid2() {
		return cosid2;
	}

	public void setCosid2(Integer cosid2) {
		this.cosid2 = cosid2;
	}

	public Integer getPkgid2() {
		return pkgid2;
	}

	public void setPkgid2(Integer pkgid2) {
		this.pkgid2 = pkgid2;
	}

	public Integer getOrd2() {
		return ord2;
	}

	public void setOrd2(Integer ord2) {
		this.ord2 = ord2;
	}

	private Integer pkgid2;
	private Integer ord2;

	private String cosid;
	private String ord;

	public String getOrd() {
		return ord;
	}

	public void setOrd(String ord) {
		this.ord = ord;
	}

	public String getCosid() {
		return cosid;
	}

	public void setCosid(String cosid) {
		this.cosid = cosid;
	}

	public String getImg1() {
		return img1;
	}

	public void setImg1(String img1) {
		this.img1 = img1;
	}

	public String getImg2() {
		return img2;
	}

	public void setImg2(String img2) {
		this.img2 = img2;
	}

	public String getImg3() {
		return img3;
	}

	public void setImg3(String img3) {
		this.img3 = img3;
	}

	private String img2;
	private String img3;

	private String img4;

	public String getImg4() {
		return img4;
	}

	public void setImg4(String img4) {
		this.img4 = img4;
	}

	private String cotag1;

	public String getCotag1() {
		return cotag1;
	}

	public void setCotag1(String cotag1) {
		this.cotag1 = cotag1;
	}

	public String getCotag2() {
		return cotag2;
	}

	public void setCotag2(String cotag2) {
		this.cotag2 = cotag2;
	}

	public String getCotag3() {
		return cotag3;
	}

	public void setCotag3(String cotag3) {
		this.cotag3 = cotag3;
	}

	public String getCotarget1() {
		return cotarget1;
	}

	public void setCotarget1(String cotarget1) {
		this.cotarget1 = cotarget1;
	}

	public String getCotarget2() {
		return cotarget2;
	}

	public void setCotarget2(String cotarget2) {
		this.cotarget2 = cotarget2;
	}

	public String getCotarget3() {
		return cotarget3;
	}

	public void setCotarget3(String cotarget3) {
		this.cotarget3 = cotarget3;
	}

	private String cotag2;
	private String cotag3;
	private String cotarget1;
	private String cotarget2;
	private String cotarget3;

	private String cont;

	public String getCont() {
		return cont;
	}

	public void setCont(String cont) {
		this.cont = cont;
	}

	public String getTarget() {
		return target;
	}

	public void setTarget(String target) {
		this.target = target;
	}

	private String target;

	private String pkgtag;
	private String tutorid;

	public String getTutorid() {
		return tutorid;
	}

	public void setTutorid(String tutorid) {
		this.tutorid = tutorid;
	}

	private String ctcode;

	public String getCtcode() {
		return ctcode;
	}

	public void setCtcode(String ctcode) {
		this.ctcode = ctcode;
	}

	private String ttname;

	public String getTtname() {
		return ttname;
	}

	public void setTtname(String ttname) {
		this.ttname = ttname;
	}

	private String code;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getCodename() {
		return codename;
	}

	public void setCodename(String codename) {
		this.codename = codename;
	}

	private String codename;

	private String pucnt;

	public String getPucnt() {
		return pucnt;
	}

	public void setPucnt(String pucnt) {
		this.pucnt = pucnt;
	}

	public String getPkgtag() {
		return pkgtag;
	}

	public void setPkgtag(String pkgtag) {
		this.pkgtag = pkgtag;
	}

	public String getPkgprice() {
		return pkgprice;
	}

	public void setPkgprice(String pkgprice) {
		this.pkgprice = pkgprice;
	}

	public String getPkgmemo() {
		return pkgmemo;
	}

	public void setPkgmemo(String pkgmemo) {
		this.pkgmemo = pkgmemo;
	}

	public String getCscnt() {
		return cscnt;
	}

	public void setCscnt(String cscnt) {
		this.cscnt = cscnt;
	}

	public String getPzcnt() {
		return pzcnt;
	}

	public void setPzcnt(String pzcnt) {
		this.pzcnt = pzcnt;
	}

	private String pkgprice;
	private String pkgmemo;

	private String pkgmemo2;

	public String getPkgmemo2() {
		return pkgmemo2;
	}

	public void setPkgmemo2(String pkgmemo2) {
		this.pkgmemo2 = pkgmemo2;
	}

	private String cscnt;
	private String pzcnt;

	private Integer pgsn;

	public Integer getPgsn() {
		return pgsn;
	}

	public void setPgsn(Integer pgsn) {
		this.pgsn = pgsn;
	}

	private String cucnt;
	private String cpcnt;

	public String getCpcnt() {
		return cpcnt;
	}

	public void setCpcnt(String cpcnt) {
		this.cpcnt = cpcnt;
	}

	public String getCucnt() {
		return cucnt;
	}

	public void setCucnt(String cucnt) {
		this.cucnt = cucnt;
	}

	public String getUsid() {
		return usid;
	}

	public void setUsid(String usid) {
		this.usid = usid;
	}

	public String getChapid() {
		return chapid;
	}

	public void setChapid(String chapid) {
		this.chapid = chapid;
	}

	public String getStudtime() {
		return studtime;
	}

	public void setStudtime(String studtime) {
		this.studtime = studtime;
	}

	public String getRuntime() {
		return runtime;
	}

	public void setRuntime(String runtime) {
		this.runtime = runtime;
	}

	private String cptitle;

	public String getCptitle() {
		return cptitle;
	}

	public void setCptitle(String cptitle) {
		this.cptitle = cptitle;
	}

	public String getCpruntime() {
		return cpruntime;
	}

	public void setCpruntime(String cpruntime) {
		this.cpruntime = cpruntime;
	}

	private String cpruntime;

	private String rate;

	public String getRate() {
		return rate;
	}

	public void setRate(String rate) {
		this.rate = rate;
	}

	private String usid;
	private String chapid;
	private String studtime;
	private String runtime;

	private String pkgid;

	public String getPkgid() {
		return pkgid;
	}

	public void setPkgid(String pkgid) {
		this.pkgid = pkgid;
	}

	public String getPkgtitle() {
		return pkgtitle;
	}

	public void setPkgtitle(String pkgtitle) {
		this.pkgtitle = pkgtitle;
	}

	private String pkgtitle;

	private String courseid;

	public String getCourseid() {
		return courseid;
	}

	public void setCourseid(String courseid) {
		this.courseid = courseid;
	}

	public String getUserid() {
		return userid;
	}

	public void setUserid(String userid) {
		this.userid = userid;
	}

	public String getBilltype() {
		return billtype;
	}

	public void setBilltype(String billtype) {
		this.billtype = billtype;
	}

	private String cknewsign;

	public String getCknewsign() {
		return cknewsign;
	}

	public void setCknewsign(String cknewsign) {
		this.cknewsign = cknewsign;
	}

	public String getCkbest() {
		return ckbest;
	}

	public void setCkbest(String ckbest) {
		this.ckbest = ckbest;
	}

	public String getCkpopular() {
		return ckpopular;
	}

	public void setCkpopular(String ckpopular) {
		this.ckpopular = ckpopular;
	}

	public String getCkrecom() {
		return ckrecom;
	}

	public void setCkrecom(String ckrecom) {
		this.ckrecom = ckrecom;
	}

	public String getCksale() {
		return cksale;
	}

	public void setCksale(String cksale) {
		this.cksale = cksale;
	}

	public String getCkexperi() {
		return ckexperi;
	}

	public void setCkexperi(String ckexperi) {
		this.ckexperi = ckexperi;
	}

	private String ckbest;
	private String ckpopular;
	private String ckrecom;
	private String cksale;
	private String ckexperi;

	private String porgprice;
	private String pdcr;

	private String experi;

	private String mcnt;

	public String getMcnt() {
		return mcnt;
	}

	public void setMcnt(String mcnt) {
		this.mcnt = mcnt;
	}

	public String getExperi() {
		return experi;
	}

	public void setExperi(String experi) {
		this.experi = experi;
	}

	public String getWdate() {
		return wdate;
	}

	public void setWdate(String wdate) {
		this.wdate = wdate;
	}

	public String getOrgprice() {
		return orgprice;
	}

	public void setOrgprice(String orgprice) {
		this.orgprice = orgprice;
	}

	public String getTx() {
		return tx;
	}

	public void setTx(String tx) {
		this.tx = tx;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	private String userid;

	public String getPorgprice() {
		return porgprice;
	}

	public void setPorgprice(String porgprice) {
		this.porgprice = porgprice;
	}

	public String getPdcr() {
		return pdcr;
	}

	public void setPdcr(String pdcr) {
		this.pdcr = pdcr;
	}

	private String cosimg1;

	private String cosimg4;

	public String getCosimg4() {
		return cosimg4;
	}

	public void setCosimg4(String cosimg4) {
		this.cosimg4 = cosimg4;
	}

	public String getCosimg1() {
		return cosimg1;
	}

	public void setCosimg1(String cosimg1) {
		this.cosimg1 = cosimg1;
	}

	public String getCosimg2() {
		return cosimg2;
	}

	public void setCosimg2(String cosimg2) {
		this.cosimg2 = cosimg2;
	}

	public String getCosimg3() {
		return cosimg3;
	}

	public void setCosimg3(String cosimg3) {
		this.cosimg3 = cosimg3;
	}

	private String cosimg2;
	private String cosimg3;

	private String cosimg5;

	public String getCosimg5() {
		return cosimg5;
	}

	public void setCosimg5(String cosimg5) {
		this.cosimg5 = cosimg5;
	}

	private MultipartFile cosimg1file;
	private MultipartFile cosimg2file;

	public MultipartFile getCosimg2file() {
		return cosimg2file;
	}

	public void setCosimg2file(MultipartFile cosimg2file) {
		this.cosimg2file = cosimg2file;
	}

	public MultipartFile getCosimg3file() {
		return cosimg3file;
	}

	public void setCosimg3file(MultipartFile cosimg3file) {
		this.cosimg3file = cosimg3file;
	}

	private MultipartFile cosimg3file;
	private MultipartFile cosimg4file;

	private MultipartFile cosimg5file;

	public MultipartFile getCosimg5file() {
		return cosimg5file;
	}

	public void setCosimg5file(MultipartFile cosimg5file) {
		this.cosimg5file = cosimg5file;
	}

	public MultipartFile getCosimg4file() {
		return cosimg4file;
	}

	public void setCosimg4file(MultipartFile cosimg4file) {
		this.cosimg4file = cosimg4file;
	}

	public MultipartFile getCosimg1file() {
		return cosimg1file;
	}

	public void setCosimg1file(MultipartFile cosimg1file) {
		this.cosimg1file = cosimg1file;
	}

	private String billtype;
	private String wdate;

	private String orgprice;
	private String tx;
	private String username;

	private Integer sn;
	private String coid;
	private String title;
	private String tottime;
	private String typecode;
	private String totheartnum;

	private String tgcode;

	public String getTgcode() {
		return tgcode;
	}

	public void setTgcode(String tgcode) {
		this.tgcode = tgcode;
	}

	public String getTgname() {
		return tgname;
	}

	public void setTgname(String tgname) {
		this.tgname = tgname;
	}

	private String tgname;

	private String etcgoid;

	public String getEtcgoid() {
		return etcgoid;
	}

	public void setEtcgoid(String etcgoid) {
		this.etcgoid = etcgoid;
	}

	private String intro;
	private String price;
	private String curriculum;
	private String detaildesc;
	private String dday;
	private List<CotagVO> tagList;
	private List<CotargetVO> targetList;
	private String large;

	public Integer getSn() {
		return sn;
	}

	public void setSn(Integer sn) {
		this.sn = sn;
	}

	public String getCoid() {
		return coid;
	}

	public void setCoid(String coid) {
		this.coid = coid;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getTottime() {
		return tottime;
	}

	public void setTottime(String tottime) {
		this.tottime = tottime;
	}

	public String getTypecode() {
		return typecode;
	}

	public void setTypecode(String typecode) {
		this.typecode = typecode;
	}

	public String getTotheartnum() {
		return totheartnum;
	}

	public void setTotheartnum(String totheartnum) {
		this.totheartnum = totheartnum;
	}

	public String getIntro() {
		return intro;
	}

	public void setIntro(String intro) {
		this.intro = intro;
	}

	public String getPrice() {
		return price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getCurriculum() {
		return curriculum;
	}

	public void setCurriculum(String curriculum) {
		this.curriculum = curriculum;
	}

	public String getDetaildesc() {
		return detaildesc;
	}

	public void setDetaildesc(String detaildesc) {
		this.detaildesc = detaildesc;
	}

	public String getDday() {
		return dday;
	}

	public void setDday(String dday) {
		this.dday = dday;
	}

	public List<CotagVO> getTagList() {
		return tagList;
	}

	public void setTagList(List<CotagVO> tagList) {
		this.tagList = tagList;
	}

	public List<CotargetVO> getTargetList() {
		return targetList;
	}

	public void setTargetList(List<CotargetVO> targetList) {
		this.targetList = targetList;
	}

	public String getLarge() {
		return large;
	}

	public void setLarge(String large) {
		this.large = large;
	}

	@Override
	public String toString() {
		return "CourseVO [sn=" + sn + ", coid=" + coid + ", title=" + title + ", tottime=" + tottime + ", typecode="
				+ typecode + ", totheartnum=" + totheartnum + ", intro=" + intro + ", price=" + price + ", curriculum="
				+ curriculum + ", detaildesc=" + detaildesc + ", dday=" + dday + ", tagList=" + tagList
				+ ", targetList=" + targetList + ", large=" + large + "]\n";
	}

}
