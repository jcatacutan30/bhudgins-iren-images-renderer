package iren.ui.controllers;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

import org.apache.commons.lang3.SystemUtils;

import JLog2.JLog;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.BPath;
import hudgins.bobby.data.BProp;
import iren.ui.MainUI;

public class OutputButton extends JButton implements ActionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3905569519790922648L;

	public OutputButton(Container parent) {

		Image icon = null;
		Image iconHover = null;
		
		try {
			icon = ImageIO.read(getClass().getResourceAsStream("/button-folder.png"));
			iconHover = ImageIO.read(getClass().getResourceAsStream("/button-folder-hover.png"));
		} catch (IOException e) {}
		
		if (icon != null && iconHover != null) {
			
			Image img = icon.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
			setIcon(new ImageIcon(img));
	
			Image imgHover = iconHover.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
			setRolloverIcon(new ImageIcon(imgHover));
		}
		else {
			setText("G");
		}
		
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setToolTipText("Start Render");
		
		setOpaque(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		
		Insets insets = new Insets(0, 0, 0, 0);
		if (SystemUtils.IS_OS_WINDOWS)
			insets = new Insets(0, 5, 0, 5);
		
		addActionListener(this);
		
		GBC gbc = new GBC(2, 0);
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "outputButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {

		String dir = BPath.fixSeparator(BProp.get("outputDir"));
		File file = new File(dir);
		File file2 = file.getParentFile();
		
		try { Desktop.getDesktop().open(file); return; }
		catch (Exception exc) { JLog.error("Unable to open " + dir); }

		try { Desktop.getDesktop().open(file2); return; }
		catch (Exception exc) { JLog.error("Unable to open /"); }
	}
}
