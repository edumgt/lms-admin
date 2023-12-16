package com.khsmart.kr;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public class VmonthVO {

	private List<MultipartFile> uploadfile;

	public List<MultipartFile> getUploadfile() {
		return uploadfile;
	}

	public void setUploadfile(List<MultipartFile> uploadfile) {
		this.uploadfile = uploadfile;
	}

	private String yyyymmdd;
	
	private String area;
	
	
	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	private String taxmoney;
	
	public String getTaxmoney() {
		return taxmoney;
	}

	public void setTaxmoney(String taxmoney) {
		this.taxmoney = taxmoney;
	}

	private String paykind;
	
	public String getPaykind() {
		return paykind;
	}

	public void setPaykind(String paykind) {
		this.paykind = paykind;
	}

	private String taxday;
	
	
	
	
	public String getTaxday() {
		return taxday;
	}

	public void setTaxday(String taxday) {
		this.taxday = taxday;
	}

	private String cnt;
	
	public String getCnt() {
		return cnt;
	}

	public void setCnt(String cnt) {
		this.cnt = cnt;
	}

	private String total;
	
	public String getTotal() {
		return total;
	}

	public void setTotal(String total) {
		this.total = total;
	}

	public String getRemonth() {
		return remonth;
	}

	public void setRemonth(String remonth) {
		this.remonth = remonth;
	}

	public String getSenddate() {
		return senddate;
	}

	public void setSenddate(String senddate) {
		this.senddate = senddate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getPayment() {
		return payment;
	}

	public void setPayment(String payment) {
		this.payment = payment;
	}

	public String getSendok() {
		return sendok;
	}

	public void setSendok(String sendok) {
		this.sendok = sendok;
	}

	public String getStartdate() {
		return startdate;
	}

	public void setStartdate(String startdate) {
		this.startdate = startdate;
	}

	public String getStatuschange() {
		return statuschange;
	}

	public void setStatuschange(String statuschange) {
		this.statuschange = statuschange;
	}

	private String remonth;
	private String senddate;
	private String status;
	
	private String payment;
	
	
	
	
	private String pay;
	
	public String getPay() {
		return pay;
	}

	public void setPay(String pay) {
		this.pay = pay;
	}

	private String sendok; 
	private String startdate;
	private String statuschange;
	
	
	private String mcp;
	public String getMcp() {
		return mcp;
	}

	public void setMcp(String mcp) {
		this.mcp = mcp;
	}

	public String getMaxymd() {
		return maxymd;
	}

	public void setMaxymd(String maxymd) {
		this.maxymd = maxymd;
	}

	public String getMinapcnt() {
		return minapcnt;
	}

	public void setMinapcnt(String minapcnt) {
		this.minapcnt = minapcnt;
	}

	private String maxymd;
	private String minapcnt;
	
	

	public String getYyyymmdd() {
		return yyyymmdd;
	}

	public void setYyyymmdd(String yyyymmdd) {
		this.yyyymmdd = yyyymmdd;
	}

	private String idx;

	public String getIdx() {
		return idx;
	}

	public void setIdx(String idx) {
		this.idx = idx;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getPaymonth() {
		return paymonth;
	}

	public void setPaymonth(String paymonth) {
		this.paymonth = paymonth;
	}

	public String getIndate() {
		return indate;
	}

	public void setIndate(String indate) {
		this.indate = indate;
	}

	public String getBpaykind() {
		return bpaykind;
	}

	public void setBpaykind(String bpaykind) {
		this.bpaykind = bpaykind;
	}

	public String getBpayment() {
		return bpayment;
	}

	public void setBpayment(String bpayment) {
		this.bpayment = bpayment;
	}

	public String getApayment() {
		return apayment;
	}

	public void setApayment(String apayment) {
		this.apayment = apayment;
	}

	public String getApaykind() {
		return apaykind;
	}

	public void setApaykind(String apaykind) {
		this.apaykind = apaykind;
	}

	public String getPayday() {
		return payday;
	}

	public void setPayday(String payday) {
		this.payday = payday;
	}

	public String getCompanyname() {
		return companyname;
	}

	public void setCompanyname(String companyname) {
		this.companyname = companyname;
	}

	public String getSeller() {
		return seller;
	}

	public void setSeller(String seller) {
		this.seller = seller;
	}

	public String getBankname() {
		return bankname;
	}

	public void setBankname(String bankname) {
		this.bankname = bankname;
	}

	private String id;
	private String paymonth;
	private String indate;
	private String bpaykind;
	private String bpayment;
	private String apayment;
	private String apaykind;
	private String payday;
	private String companyname;
	private String seller;
	private String bankname;

}
