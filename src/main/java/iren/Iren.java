package iren;

import java.io.IOException;
import java.net.URISyntaxException;

import iren.ui.MainUI;
import hudgins.bobby.application.Installation;
import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;

public class Iren {
	
	public static String applicationName = "Iren";
		
	public static void main(String[] args) {
	
		try {
			
			checkInstallation();
			
			jcifs.Config.setProperty("jcifs.smb.client.disablePlainTextPasswords","false");
			
			MainUI ui = new MainUI();
			ui.setVisible(true);
			
		} catch (Exception exc) {
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
	}
	
	private static void checkInstallation() throws Exception {

		try {
			Installation.setApplication(Iren.class);
			Installation.install();
		} catch (IOException | URISyntaxException exc) {
			throw new Exception("Installation error: " + exc.getMessage());
		}
		
		try {
			
			BProp.loadProperties();
			
			try {
				Installation.update(BProp.get("updateServer"), BProp.get("applicationVersion"));
			}
			catch (Exception exc) {
				JLog.error("Update Error");
				JLog.printStackTrace(exc);
			}
			
		} catch (IOException e) {
			throw new Exception("Unable to load application properties. " + e.getMessage());
		}
	}

}
