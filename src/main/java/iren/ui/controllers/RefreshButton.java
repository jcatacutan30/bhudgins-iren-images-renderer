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
import iren.ui.sections.ActionSub2Panel;

public class RefreshButton extends JButton implements ActionListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4500773546398489582L;

	public RefreshButton(Container parent) {

		Image icon = null;
		Image iconHover = null;
		
		try {
			icon = ImageIO.read(getClass().getResourceAsStream("/button-refresh.png"));
			iconHover = ImageIO.read(getClass().getResourceAsStream("/button-refresh-hover.png"));
		} catch (IOException e) {}
		
		if (icon != null && iconHover != null) {
			
			Image img = icon.getScaledInstance(15, 15, Image.SCALE_SMOOTH);
			setIcon(new ImageIcon(img));
	
			Image imgHover = iconHover.getScaledInstance(15, 15, Image.SCALE_SMOOTH);
			setRolloverIcon(new ImageIcon(imgHover));
		}
		else {
			setText("G");
		}
		
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setToolTipText("Refresh Iren");
		setVisible(false);
		
		setOpaque(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		
		Insets insets = new Insets(0, 0, 0, 0);
		if (SystemUtils.IS_OS_WINDOWS)
			insets = new Insets(0, 5, 0, 5);
		
		addActionListener(this);
		
		GBC gbc = new GBC(4, 0);
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "refreshButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		ActionSub2Panel.refresh();
	}
}
