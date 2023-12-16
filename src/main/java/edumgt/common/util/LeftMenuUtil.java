package edumgt.common.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class LeftMenuUtil {

	public LeftMenuUtil() {
	}
	
	public static String sha256(String msg)  throws NoSuchAlgorithmException {

	    MessageDigest md = MessageDigest.getInstance("SHA-256");

	    md.update(msg.getBytes());

	    return byteToHexString(md.digest());

	}



	public static String byteToHexString(byte[] data) {

	    StringBuilder sb = new StringBuilder();

	    for(byte b : data) {

	        sb.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));

	    }

	    return sb.toString();

	}



	
	

	public String CLASSACTIVE(String _H, String vParam) {
		String s = "";
		if (_H.indexOf(vParam) > 0) {
			s = "active";
		} else {
			s = "";
		}
		return s;
	}

	public String CLASSOPEN(String _H, String vParam) {
		String s = "";
		if (_H.indexOf(vParam) > 0) {
			s = "open";
		} else {
			s = "";
		}
		return s;
	}

	

}