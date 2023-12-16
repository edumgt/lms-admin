package main.java.app.hgm.course;

import org.springframework.web.multipart.MultipartFile;

public class CourseVO {
	
	private String testname;
	
	private String pay_method;
	
	public String getPay_method() {
		return pay_method;
	}

	public void setPay_method(String pay_method) {
		this.pay_method = pay_method;
	}

	public String getTestname() {
		return testname;
	}

	public void setTestname(String testname) {
		this.testname = testname;
	}

	private String orderid;
	public String getOrderid() {
		return orderid;
	}

	public void setOrderid(String orderid) {
		this.orderid = orderid;
	}

	public String getTestcode() {
		return testcode;
	}

	public void setTestcode(String testcode) {
		this.testcode = testcode;
	}

	private String testcode;
	

	private String info_value6;

	public String getInfo_value6() {
		return info_value6;
	}

	public void setInfo_value6(String info_value6) {
		this.info_value6 = info_value6;
	}

	private String teacheridx;
	private String teacheridx2;
	private String term;
	private String info_use;
	private String sdate;
	private String edate;
	private Integer total_price;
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
	private String memid;
	private String midx;
	private String total;
	private String movname;
	private String play;
	private String catname;
	private String catcode;
	private String status;
	private String cancelmsg;
	private String order_date;
	private String pay_date;
	private String cancel_date;
	private String ordercnt;
	private String lecimg_l1;
	private String lecimg_m1;
	private String lecimg_s1;
	private String lecimg_r;
	private String leccode;
	private String lecname;
	private String pcode;
	private String cnt;
	private String attcode;
	private String vtype;
	private String mdate;
	private String strprice;
	private String pkgstcnt;
	private String reprice;
	private String milejum;
	private String suryo;
	private String suryocode;
	private String suryodate;
	private MultipartFile img1file;
	private MultipartFile img2file;
	private MultipartFile img3file;
	private MultipartFile img4file;
	private String img1;
	private String reason;
	private String diff;
	private Integer pkgusersn;
	private String dcr;
	private String elsname;
	private String adminid;
	private Integer cmbid2;
	private String openstatus;
	private String mp4url;
	private Integer pkgcosn;
	private Integer cosid2;
	private Integer pkgid2;
	private Integer ord2;
	private String cosid;
	private String ord;
	private String img2;
	private String img3;
	private String img4;
	private String cotag1;
	private String cotag2;
	private String cotag3;
	private String cotarget1;
	private String cotarget2;
	private String cotarget3;
	private String cont;
	private String target;
	private String pkgtag;
	private String tutorid;
	private String ctcode;
	private String ttname;
	private String code;
	private String codename;
	private String pucnt;
	private String pkgprice;
	private String pkgmemo;
	private String pkgmemo2;
	private String cscnt;
	private String pzcnt;
	private Integer pgsn;
	private String cucnt;
	private String cpcnt;
	private String cptitle;
	private String cpruntime;
	private String rate;
	private String usid;
	private String chapid;
	private String studtime;
	private String runtime;
	private String pkgid;
	private String pkgtitle;
	private String courseid;
	private String porgprice;
	private String pdcr;
	private String experi;
	private String mcnt;
	private String userid;
	private String cosimg1;
	private String cosimg4;
	private String cosimg2;
	private String cosimg3;
	private MultipartFile cosimg1file;
	private MultipartFile cosimg2file;
	private MultipartFile cosimg3file;
	private MultipartFile cosimg4file;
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
	private String tgname;
	private String etcgoid;
	private String intro;
	private String price;
	private String curriculum;
	private String detaildesc;
	private String dday;
	private String large;
	private String bookno;
	private String cdate;
	private String lecimg_R;
	private String prdname;
	private String prdimg_R;
	private String prdcode;

	public String getTeacheridx() {
		return this.teacheridx;
	}

	public void setTeacheridx(String teacheridx) {
		this.teacheridx = teacheridx;
	}

	public String getTeacheridx2() {
		return this.teacheridx2;
	}

	public void setTeacheridx2(String teacheridx2) {
		this.teacheridx2 = teacheridx2;
	}

	public String getTerm() {
		return this.term;
	}

	public void setTerm(String term) {
		this.term = term;
	}

	public String getSellprice() {
		return this.sellprice;
	}

	public void setSellprice(String sellprice) {
		this.sellprice = sellprice;
	}

	public String getConprice() {
		return this.conprice;
	}

	public void setConprice(String conprice) {
		this.conprice = conprice;
	}

	public String getTtname1() {
		return this.ttname1;
	}

	public void setTtname1(String ttname1) {
		this.ttname1 = ttname1;
	}

	public String getTtname2() {
		return this.ttname2;
	}

	public void setTtname2(String ttname2) {
		this.ttname2 = ttname2;
	}

	public String getNewsign() {
		return this.newsign;
	}

	public void setNewsign(String newsign) {
		this.newsign = newsign;
	}

	public String getBest() {
		return this.best;
	}

	public void setBest(String best) {
		this.best = best;
	}

	public String getPopular() {
		return this.popular;
	}

	public void setPopular(String popular) {
		this.popular = popular;
	}

	public String getRecom() {
		return this.recom;
	}

	public void setRecom(String recom) {
		this.recom = recom;
	}

	public String getSale() {
		return this.sale;
	}

	public void setSale(String sale) {
		this.sale = sale;
	}

	public String getInfo_name1() {
		return this.info_name1;
	}

	public void setInfo_name1(String info_name1) {
		this.info_name1 = info_name1;
	}

	public String getInfo_value1() {
		return this.info_value1;
	}

	public void setInfo_value1(String info_value1) {
		this.info_value1 = info_value1;
	}

	public String getInfo_name2() {
		return this.info_name2;
	}

	public void setInfo_name2(String info_name2) {
		this.info_name2 = info_name2;
	}

	public String getInfo_value2() {
		return this.info_value2;
	}

	public void setInfo_value2(String info_value2) {
		this.info_value2 = info_value2;
	}

	public String getInfo_name3() {
		return this.info_name3;
	}

	public void setInfo_name3(String info_name3) {
		this.info_name3 = info_name3;
	}

	public String getInfo_value3() {
		return this.info_value3;
	}

	public void setInfo_value3(String info_value3) {
		this.info_value3 = info_value3;
	}

	public String getInfo_name4() {
		return this.info_name4;
	}

	public void setInfo_name4(String info_name4) {
		this.info_name4 = info_name4;
	}

	public String getInfo_value4() {
		return this.info_value4;
	}

	public void setInfo_value4(String info_value4) {
		this.info_value4 = info_value4;
	}

	public String getInfo_name5() {
		return this.info_name5;
	}

	public void setInfo_name5(String info_name5) {
		this.info_name5 = info_name5;
	}

	public String getInfo_value5() {
		return this.info_value5;
	}

	public void setInfo_value5(String info_value5) {
		this.info_value5 = info_value5;
	}

	public String getContent() {
		return this.content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getLec_book() {
		return this.lec_book;
	}

	public void setLec_book(String lec_book) {
		this.lec_book = lec_book;
	}

	public String getInfo_use() {
		return this.info_use;
	}

	public void setInfo_use(String info_use) {
		this.info_use = info_use;
	}

	public String getSdate() {
		return this.sdate;
	}

	public void setSdate(String sdate) {
		this.sdate = sdate;
	}

	public String getEdate() {
		return this.edate;
	}

	public void setEdate(String edate) {
		this.edate = edate;
	}

	public Integer getTotal_price() {
		return this.total_price;
	}

	public void setTotal_price(Integer total_price) {
		this.total_price = total_price;
	}

	public String getType() {
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getMemid() {
		return this.memid;
	}

	public void setMemid(String memid) {
		this.memid = memid;
	}

	public String getMidx() {
		return this.midx;
	}

	public void setMidx(String midx) {
		this.midx = midx;
	}

	public String getTotal() {
		return this.total;
	}

	public void setTotal(String total) {
		this.total = total;
	}

	public String getMovname() {
		return this.movname;
	}

	public void setMovname(String movname) {
		this.movname = movname;
	}

	public String getPlay() {
		return this.play;
	}

	public void setPlay(String play) {
		this.play = play;
	}

	public String getCatname() {
		return this.catname;
	}

	public void setCatname(String catname) {
		this.catname = catname;
	}

	public String getCatcode() {
		return this.catcode;
	}

	public void setCatcode(String catcode) {
		this.catcode = catcode;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCancelmsg() {
		return this.cancelmsg;
	}

	public void setCancelmsg(String cancelmsg) {
		this.cancelmsg = cancelmsg;
	}

	public String getOrder_date() {
		return this.order_date;
	}

	public void setOrder_date(String order_date) {
		this.order_date = order_date;
	}

	public String getPay_date() {
		return this.pay_date;
	}

	public void setPay_date(String pay_date) {
		this.pay_date = pay_date;
	}

	public String getCancel_date() {
		return this.cancel_date;
	}

	public void setCancel_date(String cancel_date) {
		this.cancel_date = cancel_date;
	}

	public String getOrdercnt() {
		return this.ordercnt;
	}

	public void setOrdercnt(String ordercnt) {
		this.ordercnt = ordercnt;
	}

	public String getLecimg_l1() {
		return this.lecimg_l1;
	}

	public void setLecimg_l1(String lecimg_l1) {
		this.lecimg_l1 = lecimg_l1;
	}

	public String getLecimg_m1() {
		return this.lecimg_m1;
	}

	public void setLecimg_m1(String lecimg_m1) {
		this.lecimg_m1 = lecimg_m1;
	}

	public String getLecimg_s1() {
		return this.lecimg_s1;
	}

	public void setLecimg_s1(String lecimg_s1) {
		this.lecimg_s1 = lecimg_s1;
	}

	public String getLecimg_r() {
		return this.lecimg_r;
	}

	public void setLecimg_r(String lecimg_r) {
		this.lecimg_r = lecimg_r;
	}

	public String getLeccode() {
		return this.leccode;
	}

	public void setLeccode(String leccode) {
		this.leccode = leccode;
	}

	public String getPcode() {
		return this.pcode;
	}

	public void setPcode(String pcode) {
		this.pcode = pcode;
	}

	public String getCnt() {
		return this.cnt;
	}

	public void setCnt(String cnt) {
		this.cnt = cnt;
	}

	public String getLecname() {
		return this.lecname;
	}

	public void setLecname(String lecname) {
		this.lecname = lecname;
	}

	public String getAttcode() {
		return this.attcode;
	}

	public void setAttcode(String attcode) {
		this.attcode = attcode;
	}

	public String getVtype() {
		return this.vtype;
	}

	public void setVtype(String vtype) {
		this.vtype = vtype;
	}

	public String getStrprice() {
		return this.strprice;
	}

	public void setStrprice(String strprice) {
		this.strprice = strprice;
	}

	public String getMdate() {
		return this.mdate;
	}

	public void setMdate(String mdate) {
		this.mdate = mdate;
	}

	public String getPkgstcnt() {
		return this.pkgstcnt;
	}

	public void setPkgstcnt(String pkgstcnt) {
		this.pkgstcnt = pkgstcnt;
	}

	public String getMilejum() {
		return this.milejum;
	}

	public void setMilejum(String milejum) {
		this.milejum = milejum;
	}

	public String getReprice() {
		return this.reprice;
	}

	public void setReprice(String reprice) {
		this.reprice = reprice;
	}

	public String getSuryo() {
		return this.suryo;
	}

	public void setSuryo(String suryo) {
		this.suryo = suryo;
	}

	public String getSuryocode() {
		return this.suryocode;
	}

	public void setSuryocode(String suryocode) {
		this.suryocode = suryocode;
	}

	public String getSuryodate() {
		return this.suryodate;
	}

	public void setSuryodate(String suryodate) {
		this.suryodate = suryodate;
	}

	public MultipartFile getImg1file() {
		return this.img1file;
	}

	public void setImg1file(MultipartFile img1file) {
		this.img1file = img1file;
	}

	public MultipartFile getImg2file() {
		return this.img2file;
	}

	public void setImg2file(MultipartFile img2file) {
		this.img2file = img2file;
	}

	public MultipartFile getImg3file() {
		return this.img3file;
	}

	public void setImg3file(MultipartFile img3file) {
		this.img3file = img3file;
	}

	public MultipartFile getImg4file() {
		return this.img4file;
	}

	public void setImg4file(MultipartFile img4file) {
		this.img4file = img4file;
	}

	public String getReason() {
		return this.reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getDiff() {
		return this.diff;
	}

	public void setDiff(String diff) {
		this.diff = diff;
	}

	public Integer getPkgusersn() {
		return this.pkgusersn;
	}

	public void setPkgusersn(Integer pkgusersn) {
		this.pkgusersn = pkgusersn;
	}

	public String getElsname() {
		return this.elsname;
	}

	public void setElsname(String elsname) {
		this.elsname = elsname;
	}

	public String getAdminid() {
		return this.adminid;
	}

	public void setAdminid(String adminid) {
		this.adminid = adminid;
	}

	public Integer getCmbid2() {
		return this.cmbid2;
	}

	public void setCmbid2(Integer cmbid2) {
		this.cmbid2 = cmbid2;
	}

	public String getOpenstatus() {
		return this.openstatus;
	}

	public void setOpenstatus(String openstatus) {
		this.openstatus = openstatus;
	}

	public String getDcr() {
		return this.dcr;
	}

	public void setDcr(String dcr) {
		this.dcr = dcr;
	}

	public String getMp4url() {
		return this.mp4url;
	}

	public void setMp4url(String mp4url) {
		this.mp4url = mp4url;
	}

	public Integer getPkgcosn() {
		return this.pkgcosn;
	}

	public void setPkgcosn(Integer pkgcosn) {
		this.pkgcosn = pkgcosn;
	}

	public Integer getCosid2() {
		return this.cosid2;
	}

	public void setCosid2(Integer cosid2) {
		this.cosid2 = cosid2;
	}

	public Integer getPkgid2() {
		return this.pkgid2;
	}

	public void setPkgid2(Integer pkgid2) {
		this.pkgid2 = pkgid2;
	}

	public Integer getOrd2() {
		return this.ord2;
	}

	public void setOrd2(Integer ord2) {
		this.ord2 = ord2;
	}

	public String getOrd() {
		return this.ord;
	}

	public void setOrd(String ord) {
		this.ord = ord;
	}

	public String getCosid() {
		return this.cosid;
	}

	public void setCosid(String cosid) {
		this.cosid = cosid;
	}

	public String getImg1() {
		return this.img1;
	}

	public void setImg1(String img1) {
		this.img1 = img1;
	}

	public String getImg2() {
		return this.img2;
	}

	public void setImg2(String img2) {
		this.img2 = img2;
	}

	public String getImg3() {
		return this.img3;
	}

	public void setImg3(String img3) {
		this.img3 = img3;
	}

	public String getImg4() {
		return this.img4;
	}

	public void setImg4(String img4) {
		this.img4 = img4;
	}

	public String getCotag1() {
		return this.cotag1;
	}

	public void setCotag1(String cotag1) {
		this.cotag1 = cotag1;
	}

	public String getCotag2() {
		return this.cotag2;
	}

	public void setCotag2(String cotag2) {
		this.cotag2 = cotag2;
	}

	public String getCotag3() {
		return this.cotag3;
	}

	public void setCotag3(String cotag3) {
		this.cotag3 = cotag3;
	}

	public String getCotarget1() {
		return this.cotarget1;
	}

	public void setCotarget1(String cotarget1) {
		this.cotarget1 = cotarget1;
	}

	public String getCotarget2() {
		return this.cotarget2;
	}

	public void setCotarget2(String cotarget2) {
		this.cotarget2 = cotarget2;
	}

	public String getCotarget3() {
		return this.cotarget3;
	}

	public void setCotarget3(String cotarget3) {
		this.cotarget3 = cotarget3;
	}

	public String getCont() {
		return this.cont;
	}

	public void setCont(String cont) {
		this.cont = cont;
	}

	public String getTarget() {
		return this.target;
	}

	public void setTarget(String target) {
		this.target = target;
	}

	public String getTutorid() {
		return this.tutorid;
	}

	public void setTutorid(String tutorid) {
		this.tutorid = tutorid;
	}

	public String getCtcode() {
		return this.ctcode;
	}

	public void setCtcode(String ctcode) {
		this.ctcode = ctcode;
	}

	public String getTtname() {
		return this.ttname;
	}

	public void setTtname(String ttname) {
		this.ttname = ttname;
	}

	public String getCode() {
		return this.code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getCodename() {
		return this.codename;
	}

	public void setCodename(String codename) {
		this.codename = codename;
	}

	public String getPucnt() {
		return this.pucnt;
	}

	public void setPucnt(String pucnt) {
		this.pucnt = pucnt;
	}

	public String getPkgtag() {
		return this.pkgtag;
	}

	public void setPkgtag(String pkgtag) {
		this.pkgtag = pkgtag;
	}

	public String getPkgprice() {
		return this.pkgprice;
	}

	public void setPkgprice(String pkgprice) {
		this.pkgprice = pkgprice;
	}

	public String getPkgmemo() {
		return this.pkgmemo;
	}

	public void setPkgmemo(String pkgmemo) {
		this.pkgmemo = pkgmemo;
	}

	public String getCscnt() {
		return this.cscnt;
	}

	public void setCscnt(String cscnt) {
		this.cscnt = cscnt;
	}

	public String getPzcnt() {
		return this.pzcnt;
	}

	public void setPzcnt(String pzcnt) {
		this.pzcnt = pzcnt;
	}

	public String getPkgmemo2() {
		return this.pkgmemo2;
	}

	public void setPkgmemo2(String pkgmemo2) {
		this.pkgmemo2 = pkgmemo2;
	}

	public Integer getPgsn() {
		return this.pgsn;
	}

	public void setPgsn(Integer pgsn) {
		this.pgsn = pgsn;
	}

	public String getCpcnt() {
		return this.cpcnt;
	}

	public void setCpcnt(String cpcnt) {
		this.cpcnt = cpcnt;
	}

	public String getCucnt() {
		return this.cucnt;
	}

	public void setCucnt(String cucnt) {
		this.cucnt = cucnt;
	}

	public String getUsid() {
		return this.usid;
	}

	public void setUsid(String usid) {
		this.usid = usid;
	}

	public String getChapid() {
		return this.chapid;
	}

	public void setChapid(String chapid) {
		this.chapid = chapid;
	}

	public String getStudtime() {
		return this.studtime;
	}

	public void setStudtime(String studtime) {
		this.studtime = studtime;
	}

	public String getRuntime() {
		return this.runtime;
	}

	public void setRuntime(String runtime) {
		this.runtime = runtime;
	}

	public String getCptitle() {
		return this.cptitle;
	}

	public void setCptitle(String cptitle) {
		this.cptitle = cptitle;
	}

	public String getCpruntime() {
		return this.cpruntime;
	}

	public void setCpruntime(String cpruntime) {
		this.cpruntime = cpruntime;
	}

	public String getRate() {
		return this.rate;
	}

	public void setRate(String rate) {
		this.rate = rate;
	}

	public String getPkgid() {
		return this.pkgid;
	}

	public void setPkgid(String pkgid) {
		this.pkgid = pkgid;
	}

	public String getPkgtitle() {
		return this.pkgtitle;
	}

	public void setPkgtitle(String pkgtitle) {
		this.pkgtitle = pkgtitle;
	}

	public String getCourseid() {
		return this.courseid;
	}

	public void setCourseid(String courseid) {
		this.courseid = courseid;
	}

	public String getUserid() {
		return this.userid;
	}

	public void setUserid(String userid) {
		this.userid = userid;
	}

	public String getBilltype() {
		return this.billtype;
	}

	public void setBilltype(String billtype) {
		this.billtype = billtype;
	}

	public String getMcnt() {
		return this.mcnt;
	}

	public void setMcnt(String mcnt) {
		this.mcnt = mcnt;
	}

	public String getExperi() {
		return this.experi;
	}

	public void setExperi(String experi) {
		this.experi = experi;
	}

	public String getWdate() {
		return this.wdate;
	}

	public void setWdate(String wdate) {
		this.wdate = wdate;
	}

	public String getOrgprice() {
		return this.orgprice;
	}

	public void setOrgprice(String orgprice) {
		this.orgprice = orgprice;
	}

	public String getTx() {
		return this.tx;
	}

	public void setTx(String tx) {
		this.tx = tx;
	}

	public String getUsername() {
		return this.username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPorgprice() {
		return this.porgprice;
	}

	public void setPorgprice(String porgprice) {
		this.porgprice = porgprice;
	}

	public String getPdcr() {
		return this.pdcr;
	}

	public void setPdcr(String pdcr) {
		this.pdcr = pdcr;
	}

	public String getCosimg4() {
		return this.cosimg4;
	}

	public void setCosimg4(String cosimg4) {
		this.cosimg4 = cosimg4;
	}

	public String getCosimg1() {
		return this.cosimg1;
	}

	public void setCosimg1(String cosimg1) {
		this.cosimg1 = cosimg1;
	}

	public String getCosimg2() {
		return this.cosimg2;
	}

	public void setCosimg2(String cosimg2) {
		this.cosimg2 = cosimg2;
	}

	public String getCosimg3() {
		return this.cosimg3;
	}

	public void setCosimg3(String cosimg3) {
		this.cosimg3 = cosimg3;
	}

	public MultipartFile getCosimg2file() {
		return this.cosimg2file;
	}

	public void setCosimg2file(MultipartFile cosimg2file) {
		this.cosimg2file = cosimg2file;
	}

	public MultipartFile getCosimg3file() {
		return this.cosimg3file;
	}

	public void setCosimg3file(MultipartFile cosimg3file) {
		this.cosimg3file = cosimg3file;
	}

	public MultipartFile getCosimg4file() {
		return this.cosimg4file;
	}

	public void setCosimg4file(MultipartFile cosimg4file) {
		this.cosimg4file = cosimg4file;
	}

	public MultipartFile getCosimg1file() {
		return this.cosimg1file;
	}

	public void setCosimg1file(MultipartFile cosimg1file) {
		this.cosimg1file = cosimg1file;
	}

	public String getTgcode() {
		return this.tgcode;
	}

	public void setTgcode(String tgcode) {
		this.tgcode = tgcode;
	}

	public String getTgname() {
		return this.tgname;
	}

	public void setTgname(String tgname) {
		this.tgname = tgname;
	}

	public String getEtcgoid() {
		return this.etcgoid;
	}

	public void setEtcgoid(String etcgoid) {
		this.etcgoid = etcgoid;
	}

	public Integer getSn() {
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

	public String getTitle() {
		return this.title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getTottime() {
		return this.tottime;
	}

	public void setTottime(String tottime) {
		this.tottime = tottime;
	}

	public String getTypecode() {
		return this.typecode;
	}

	public void setTypecode(String typecode) {
		this.typecode = typecode;
	}

	public String getTotheartnum() {
		return this.totheartnum;
	}

	public void setTotheartnum(String totheartnum) {
		this.totheartnum = totheartnum;
	}

	public String getIntro() {
		return this.intro;
	}

	public void setIntro(String intro) {
		this.intro = intro;
	}

	public String getPrice() {
		return this.price;
	}

	public void setPrice(String price) {
		this.price = price;
	}

	public String getCurriculum() {
		return this.curriculum;
	}

	public void setCurriculum(String curriculum) {
		this.curriculum = curriculum;
	}

	public String getDetaildesc() {
		return this.detaildesc;
	}

	public void setDetaildesc(String detaildesc) {
		this.detaildesc = detaildesc;
	}

	public String getDday() {
		return this.dday;
	}

	public void setDday(String dday) {
		this.dday = dday;
	}

	public String getLarge() {
		return this.large;
	}

	public void setLarge(String large) {
		this.large = large;
	}

	public String toString() {
		return "CourseVO [sn=" + this.sn + ", coid=" + this.coid + ", title=" + this.title + ", tottime=" + this.tottime
				+ ", typecode=" + this.typecode + ", totheartnum=" + this.totheartnum + ", intro=" + this.intro
				+ ", price=" + this.price + ", curriculum=" + this.curriculum + ", detaildesc=" + this.detaildesc
				+ ", dday=" + this.dday + ", large=" + this.large + "]\n";
	}

	public String getCdate() {
		return this.cdate;
	}

	public void setCdate(String cdate) {
		this.cdate = cdate;
	}

	public String getBookno() {
		return this.bookno;
	}

	public void setBookno(String bookno) {
		this.bookno = bookno;
	}

	public String getLecimg_R() {
		return this.lecimg_R;
	}

	public void setLecimg_R(String lecimg_R) {
		this.lecimg_R = lecimg_R;
	}

	public String getPrdname() {
		return this.prdname;
	}

	public void setPrdname(String prdname) {
		this.prdname = prdname;
	}

	public String getPrdimg_R() {
		return this.prdimg_R;
	}

	public void setPrdimg_R(String prdimg_R) {
		this.prdimg_R = prdimg_R;
	}

	public String getPrdcode() {
		return this.prdcode;
	}

	public void setPrdcode(String prdcode) {
		this.prdcode = prdcode;
	}
}
