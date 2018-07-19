package iren.ui.controllers;

import java.awt.Container;
import javax.swing.JLabel;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class ActionProgressSubLabel extends JLabel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8715205825978857373L;

	public ActionProgressSubLabel(Container parent) {
		
		GBC gbc = new GBC(0, 2);
		gbc.fill = GBC.HORIZONTAL;
		gbc.weightx = 1;
		gbc.weighty = 1;
		gbc.anchor = GBC.NORTH;
	
		MainUI.addJComp(parent, this, "actionProgressSubLabel", gbc);
	}
}
