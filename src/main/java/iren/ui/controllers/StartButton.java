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
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.apache.commons.lang3.SystemUtils;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.KillSwitch;
import iren.logic.Facilitator;
import iren.ui.MainUI;

public class StartButton extends JButton implements ActionListener, ChangeListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7054169496335883682L;

	public StartButton(Container parent) {

		Image icon = null;
		Image iconHover = null;
		
		try {
			icon = ImageIO.read(getClass().getResourceAsStream("/button-play.png"));
			iconHover = ImageIO.read(getClass().getResourceAsStream("/button-play-hover.png"));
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
		setToolTipText("Start Render");
		
		setOpaque(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		
		Insets insets = new Insets(0, 0, 0, 0);
		if (SystemUtils.IS_OS_WINDOWS)
			insets = new Insets(0, 5, 0, 5);
		
		addActionListener(this);
		
		GBC gbc = new GBC(3, 0);
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "startButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		((MainUI) MainUI.frame).setControlsEnabled(false);
		MainUI.getJComp("poNumberTextArea").setVisible(false);
		MainUI.getJComp("logTextArea").setVisible(true);
		((LogTextArea) MainUI.getJComp("logTextArea")).setText("");
		
		PoCategoryComboBox pccb = (PoCategoryComboBox) MainUI.getJComp("poCategoryComboBox");
		PoTypeComboBox ptcb = (PoTypeComboBox) MainUI.getJComp("poTypeComboBox");
		PoNumberTextArea pnta = (PoNumberTextArea) MainUI.getJComp("poNumberTextArea");
		
		Facilitator fac = new Facilitator(
			(String) pccb.getSelectedItem(),
			(String) ptcb.getSelectedItem(),
			pnta.getText()
		);
		
		fac.addListener(this);
		BThread.addCompService(fac);
		KillSwitch.turnOff();
	}

	@Override
	public void stateChanged(ChangeEvent e) {
		
		String result = e.getSource().toString();
		
		if (result.equals("Done")) {
			
			((MainUI) MainUI.frame).setControlsEnabled(true);
			MainUI.getJComp("poNumberTextArea").setVisible(false);
			MainUI.getJComp("logTextArea").setVisible(true);
		}
	}
}
