package iren;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

import JLog2.JLog;
import JLog2.Level;
import bhi.BHI;
import iren.ui.MainUI;
import hudgins.bobby.data.BProp;

public class Iren {
	
	public static String applicationName = "Iren";
		
	public static void main(String[] args) {

		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");  
		LocalDateTime now = LocalDateTime.now();  
		
		Path logFile = Paths.get(args[0], "logs", dtf.format(now), "log.log");
		JLog.setLogFile(logFile);
		JLog.setLevel(Level.DEBUG);
		
		BHI.set("iren");
	
		try {
			
			if (args.length == 0)
				JLog.error("Missing application parameters");
			
			BProp.loadProperties(Paths.get(args[0], "config.properties"));
			updateConfig(args[0]);

			jcifs.Config.setProperty("jcifs.smb.client.disablePlainTextPasswords", "false");
			jcifs.Config.setProperty("jcifs.resolveOrder", "DNS");
			jcifs.Config.setProperty("jcifs.smb.client.dfs.disabled", "false");
			jcifs.Config.setProperty("jcifs.smb.client.domain", "PH");
			jcifs.Config.setProperty("jcifs.smb.client.username", "Administrator");
			jcifs.Config.setProperty("jcifs.smb.client.password", "DVPs23nQQz");
			
			Class.forName("com.mysql.cj.jdbc.Driver");
            Class.forName("org.sqlite.JDBC");
			
			MainUI ui = new MainUI();
			ui.setVisible(true);
			
		} catch (Exception exc) {
			
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
	}
	
	public static void updateConfig(String appPath) throws IOException {
		
		InputStream is = new FileInputStream(BProp.getPath().toString());
		Properties tmpProp = new Properties();
		tmpProp.load(is);
		is.close();
		
		if (Paths.get(tmpProp.get("downloadDir").toString()).isAbsolute())
			return;
		
		BProp.update("downloadDir", Paths.get(appPath, tmpProp.getProperty("downloadDir")).toString() + File.separator);
		BProp.update("replicationDir", Paths.get(appPath, tmpProp.getProperty("replicationDir")).toString() + File.separator);
		BProp.update("outputDir", Paths.get(appPath, tmpProp.getProperty("outputDir")).toString() + File.separator);
	}

}
