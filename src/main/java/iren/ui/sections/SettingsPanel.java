package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

import JLog2.JLog;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.BProp;
import iren.ui.MainUI;
import iren.ui.SettingsUI;
import iren.ui.controllers.UpdateButton;

public class SettingsPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3652346299698416460L;
	
	private Font defaultLabelFont = new Font("Verdana", Font.PLAIN, 12);
	private Font defaultValueFont = defaultLabelFont;

	public SettingsPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(10, 10, 10, 10));
		
		defaultLabelFont = ((MainUI) MainUI.frame).getFont();
		defaultLabelFont = new Font(defaultLabelFont.getName(), Font.PLAIN, defaultLabelFont.getSize());
		defaultValueFont = new Font(defaultLabelFont.getName(), Font.PLAIN, defaultLabelFont.getSize());
		
		int row = 0;

		irenVersionLabel(row++);
		javaVersionLabel(row++);
		
		simultaneousRenderers(row++);
		outputDir(row++);
		
		simultaneousDownloads(row++);
		downloadDir(row++);
		replicationDir(row++);
		jigFontSize(row++);
		
		drecoReplication(row++);
		cleanupFiles(row++);
		splitPrime(row++);
		saveCancelButton(row++);
		
		MainUI.addJComp(parent, this, "settingsPanel", BorderLayout.CENTER);
	}
	
	private void drecoReplication(int row) {

		JLabel lbl = new JLabel("Enable Dreco Replication");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_drecoReplicationLabel", gbc);
		
		JCheckBox vlu = new JCheckBox("", BProp.getBoolean("drecoEnabled"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_drecoReplicationValue", gbc2);
		
	}
	
	private void cleanupFiles(int row) {

		JLabel lbl = new JLabel("Auto cleanup files");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_cleanupFilesLabel", gbc);
		
		JCheckBox vlu = new JCheckBox("", BProp.getBoolean("autoCleanupEnabled"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_autoCleanupValue", gbc2);
		
	}
	
	private void splitPrime(int row) {

		JLabel lbl = new JLabel("Separate Prime");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_splitPrimeLabel", gbc);
		
		JCheckBox vlu = new JCheckBox("", BProp.getBoolean("splitPrimeEnabled"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_splitPrimeValue", gbc2);
		
	}
	
	private void javaVersionLabel(int row) {

		JLabel lbl = new JLabel("Java version");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		gbc.fill = GBC.BOTH;
		gbc.weightx = 1;
		gbc.insets.bottom = 7;
		MainUI.addJComp(this, lbl, "settings_javaVersionLabel", gbc);
		
		JLabel vlu = new JLabel(System.getProperty("java.version"));
		vlu.setFont(defaultValueFont);
		GBC gbc2 = new GBC(1, row);
		gbc2.fill = GBC.BOTH;
		gbc2.weightx = 1;
		MainUI.addJComp(this, vlu, "settings_javaVersionValue", gbc2);
	}
	
	private void irenVersionLabel(int row) {
		
		JLabel lbl = new JLabel("Iren version");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		gbc.insets.bottom = 7;
		MainUI.addJComp(this, lbl, "settings_irenVersionLabel", gbc);
		
		JLabel vlu = new JLabel(BProp.get("applicationVersion"));
		vlu.setFont(defaultValueFont);
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_irenVersionValue", gbc2);
	}
	
	private void outputDir(int row) {

		JLabel lbl = new JLabel("Output directory");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_outputDirLabel", gbc);
		
		JTextField vlu = new JTextField(BProp.get("outputDir"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_outputDirValue", gbc2);
	}
	
	private void downloadDir(int row) {

		JLabel lbl = new JLabel("Download directory");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_downloadDirLabel", gbc);
		
		JTextField vlu = new JTextField(BProp.get("downloadDir"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_downloadDirValue", gbc2);
	}
	
	private void replicationDir(int row) {

		JLabel lbl = new JLabel("Replication directory");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_replicationDirLabel", gbc);
		
		JTextField vlu = new JTextField(BProp.get("replicationDir"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_replicationDirValue", gbc2);
	}
	
	private void simultaneousRenderers(int row) {

		JLabel lbl = new JLabel("Simultaneous render");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_simultaneousRenderLabel", gbc);
		
		JTextField vlu = new JTextField(BProp.get("maxRenderers"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_simultaneousRenderValue", gbc2);
	}
	
	private void simultaneousDownloads(int row) {

		JLabel lbl = new JLabel("Simultaneous download");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_simultaneousDownloadLabel", gbc);
		
		JTextField vlu = new JTextField(BProp.get("maxDownloadThreads"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_simultaneousDownloadValue", gbc2);
	}
	
	private void jigFontSize(int row) {
		
		JLabel lbl = new JLabel("Jig font size");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, row);
		MainUI.addJComp(this, lbl, "settings_jigFontSizeLabel", gbc);
		
		JTextField vlu = new JTextField(BProp.get("jig_font_size"));
		GBC gbc2 = new GBC(1, row);
		MainUI.addJComp(this, vlu, "settings_jigFontSizeValue", gbc2);
	}
	
	private void saveCancelButton(int row) {

		JPanel btnPnl = new JPanel();
		btnPnl.setLayout(new GridBagLayout());
		
		GBC gbc3 = new GBC(0, row);
		gbc3.gridwidth = 3;
		gbc3.anchor = GBC.SOUTHEAST;
		gbc3.weightx = 1;
		gbc3.weighty = 1;
		
		MainUI.addJComp(this, btnPnl, "settings_saveCancelPanel", gbc3);
		
		
		if (BProp.getBoolean("drecoEnabled")) {
			
			UpdateButton upd = new UpdateButton(this);
			
			GBC gbc0 = new GBC();
			gbc0.anchor = GBC.SOUTHWEST;
			gbc0.weightx = 1;
			gbc0.weighty = 1;
			gbc0.fill = GBC.NONE;
	
			MainUI.addJComp(btnPnl, upd, "settings_updateButton", gbc0);
		}
		
		
		JButton cnl = new JButton("Cancel");
		cnl.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				SettingsUI.self.close();
			}
		});
		
		GBC gbc = new GBC(1, 0);
		gbc.anchor = GBC.SOUTHEAST;
		gbc.weightx = 0;
		gbc.fill = GBC.NONE;
		
		JButton sve = new JButton("Save");
		sve.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					save();
					SettingsUI.self.close();	
				} catch (IOException exc) {
					JLog.error(exc.getMessage());
					JLog.printStackTrace(exc);
				}
			}
			
			private void save() throws IOException {
				BProp.update("downloadDir",
					((JTextField) MainUI.getJComp("settings_downloadDirValue")).getText());
				BProp.update("outputDir",
					((JTextField) MainUI.getJComp("settings_outputDirValue")).getText());
				BProp.update("replicationDir",
					((JTextField) MainUI.getJComp("settings_replicationDirValue")).getText());
				BProp.update("maxRenderers",
					((JTextField) MainUI.getJComp("settings_simultaneousRenderValue")).getText());
				BProp.update("maxDownloadThreads",
					((JTextField) MainUI.getJComp("settings_simultaneousDownloadValue")).getText());
				BProp.update("jig_font_size",
					((JTextField) MainUI.getJComp("settings_jigFontSizeValue")).getText());
				
				String drecoEnabled = ((JCheckBox) MainUI.getJComp("settings_drecoReplicationValue")).isSelected() ?
						"true" : "false";
				BProp.update("drecoEnabled", drecoEnabled);
				
				String autoCleanupEnabled = ((JCheckBox) MainUI.getJComp("settings_autoCleanupValue")).isSelected() ?
						"true" : "false";
				BProp.update("autoCleanupEnabled", autoCleanupEnabled);
				
				String splitPrimeEnabled = ((JCheckBox) MainUI.getJComp("settings_splitPrimeValue")).isSelected() ?
						"true" : "false";
				BProp.update("splitPrimeEnabled", splitPrimeEnabled);
			}
		});
		
		GBC gbc2 = new GBC(2, 0);
		gbc2.weightx = 0;
		gbc2.anchor = GBC.SOUTHEAST;
		gbc2.fill = GBC.NONE;
		
		MainUI.addJComp(btnPnl, cnl, "settings_cancelButton", gbc);
		MainUI.addJComp(btnPnl, sve, "settings_saveButton", gbc2);
	}
}
