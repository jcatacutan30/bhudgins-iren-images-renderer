package iren.ui.controllers;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

import org.apache.commons.lang3.SystemUtils;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;
import iren.ui.SettingsUI;

public class SettingsButton extends JButton implements ActionListener{

	/**
	 * 
	 */
	private static final long serialVersionUID = -5242833546150408812L;

	public SettingsButton (Container parent) {
		
		Image icon = null;
		Image iconHover = null;
		
		try {
			icon = ImageIO.read(getClass().getResourceAsStream("/button-settings.png"));
			iconHover = ImageIO.read(getClass().getResourceAsStream("/button-settings-hover.png"));
		} catch (IOException e) {}
		
		if (icon != null && iconHover != null) {	
			
			Image newImg = icon.getScaledInstance(20, 20, Image.SCALE_SMOOTH); 
			setIcon(new ImageIcon(newImg));

			Image imgHover = iconHover.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
			setRolloverIcon(new ImageIcon(imgHover));
		}
		else {
			setText("S");
		}

		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setToolTipText("Settings");
		
		setOpaque(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		
		addActionListener(this);

		Insets insets = new Insets(0, 0, 0, 0);
		if (SystemUtils.IS_OS_WINDOWS)
			insets = new Insets(0, 5, 0, 5);
		
		GBC gbc = new GBC(3, 0);
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		gbc.weightx = 1;
		gbc.anchor = GBC.WEST;
		
		MainUI.addJComp(parent, this, "settingsButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {

		((MainUI) MainUI.frame).setControlsEnabled(false);
		SettingsUI sui = new SettingsUI();
		
		sui.setVisible(true);
		// MainUI.frame.setVisible(false);
		// MainUI.frame.setEnabled(false);
	}
	
}
