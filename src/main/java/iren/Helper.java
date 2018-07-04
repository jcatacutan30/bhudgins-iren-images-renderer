package iren;

import jcifs.smb.NtlmPasswordAuthentication;

public class Helper {
	
	public static NtlmPasswordAuthentication getSmbAuthentication() {

		return new NtlmPasswordAuthentication("PH", "b.hudgins", "P@ssw0rd1");
	}
	
	public static String convertPathToSmb(String path) {

		path = path.replace("\\", "/");
		return "smb://" + path;
	}
}
