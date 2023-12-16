package com.ultarischool.chapter;

import edumgt.common.util.PageVO;

public class ChapterExample extends PageVO {
	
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

	private String lecname;

	private String cosn;

	public String getCosn() {
		return cosn;
	}

	public void setCosn(String cosn) {
		this.cosn = cosn;
	}

	private String code2;

	public String getCode2() {
		return code2;
	}

	public void setCode2(String code2) {
		this.code2 = code2;
	}

}
