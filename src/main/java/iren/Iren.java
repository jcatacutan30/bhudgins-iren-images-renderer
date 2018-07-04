package iren;

import java.io.IOException;

import iren.ui.MainUI;

import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;

public class Iren {
		
	public static void main(String[] args) {
		
		try {
			
			BProp.loadProperties();
			
		} catch (IOException e) {
			
			JLog.error(e.getMessage());
		}
		
		jcifs.Config.setProperty("jcifs.smb.client.disablePlainTextPasswords","false");
		
		MainUI ui = new MainUI();
		ui.setVisible(true);;
	}

}
