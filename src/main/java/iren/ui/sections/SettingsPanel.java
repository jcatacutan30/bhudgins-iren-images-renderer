package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.BProp;
import iren.ui.MainUI;

public class SettingsPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3652346299698416460L;
	
	private Font defaultLabelFont = new Font("Verdana", Font.BOLD, 12);
	private Font defaultValueFont = defaultLabelFont;

	public SettingsPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		
		defaultLabelFont = ((MainUI) MainUI.frame).getFont();
		defaultLabelFont = new Font(defaultLabelFont.getName(), Font.BOLD, defaultLabelFont.getSize());
		defaultValueFont = new Font(defaultLabelFont.getName(), Font.PLAIN, defaultLabelFont.getSize());
		
		javaVersionLabel();
		irenVersionLabel();
		
		MainUI.addJComp(parent, this, "settingsPanel", BorderLayout.CENTER);
	}
	
	private void javaVersionLabel() {

		JLabel lbl = new JLabel("Java Version ");
		lbl.setFont(defaultLabelFont);
		lbl.setBorder(new LineBorder(Color.RED));
		GBC gbc = new GBC();
		gbc.fill = GBC.BOTH;
		MainUI.addJComp(this, lbl, "javaVersionLabel", gbc);
		
		JLabel vlu = new JLabel(System.getProperty("java.version"));
		vlu.setFont(defaultValueFont);
		vlu.setBorder(new LineBorder(Color.GREEN));
		GBC gbc2 = new GBC(1, 0);
		gbc.fill = GBC.BOTH;
		MainUI.addJComp(this, vlu, "javaVersionValue", gbc2);
	}
	
	private void irenVersionLabel() {
		
		JLabel lbl = new JLabel("Iren Version");
		lbl.setFont(defaultLabelFont);
		GBC gbc = new GBC(0, 1);
		MainUI.addJComp(this, lbl, "irenVersionLabel", gbc);
		
		JLabel vlu = new JLabel(BProp.get("iren_version"));
		vlu.setFont(defaultValueFont);
		GBC gbc2 = new GBC(1, 1);
		MainUI.addJComp(this, vlu, "irenVersionValue", gbc2);
	}
}
