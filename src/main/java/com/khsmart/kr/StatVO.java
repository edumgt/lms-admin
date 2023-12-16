package com.khsmart.kr;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public class StatVO {

	private List<MultipartFile> uploadfile;

	public List<MultipartFile> getUploadfile() {
		return uploadfile;
	}

	public void setUploadfile(List<MultipartFile> uploadfile) {
		this.uploadfile = uploadfile;
	}

	private String area;
	
	private String comtype;
	
	public String getComtype() {
		return comtype;
	}

	public void setComtype(String comtype) {
		this.comtype = comtype;
	}

	private String vwcustomer;
	public String getVwcustomer() {
		return vwcustomer;
	}

	public void setVwcustomer(String vwcustomer) {
		this.vwcustomer = vwcustomer;
	}

	public String getColumnname() {
		return columnname;
	}

	public void setColumnname(String columnname) {
		this.columnname = columnname;
	}

	public String getColumncomment() {
		return columncomment;
	}

	public void setColumncomment(String columncomment) {
		this.columncomment = columncomment;
	}

	public String getTotal() {
		return total;
	}

	public void setTotal(String total) {
		this.total = total;
	}

	private String columnname;
	private String columncomment;
	
	private String total;
	
	private String tablename;

	public String getTablename() {
		return tablename;
	}

	public void setTablename(String tablename) {
		this.tablename = tablename;
	}

	private String idx;

	public String getIdx() {
		return idx;
	}

	public void setIdx(String idx) {
		this.idx = idx;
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

	public String getSeller() {
		return seller;
	}

	public void setSeller(String seller) {
		this.seller = seller;
	}

	public String getPayment() {
		return payment;
	}

	public void setPayment(String payment) {
		this.payment = payment;
	}

	public String getPayday() {
		return payday;
	}

	public void setPayday(String payday) {
		this.payday = payday;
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

	private String seller;
	private String payment;
	private String payday;
	private String sendok; 
	private String startdate;
	private String statuschange;

	private String status;


	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getCnt() {
		return cnt;
	}

	public void setCnt(String cnt) {
		this.cnt = cnt;
	}

	private String cnt;

}
