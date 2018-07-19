package iren.ui.controllers;

import java.awt.Container;
import java.awt.Insets;

import javax.swing.JLabel;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class ActionProgressMainLabel extends JLabel {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -2130200475482102738L;

	public ActionProgressMainLabel(Container parent) {
		
		GBC gbc = new GBC();
		gbc.fill = GBC.HORIZONTAL;
		gbc.weightx = 1;
		gbc.anchor = GBC.SOUTHWEST;
		gbc.insets = new Insets(15, 5, 0, 5);
	
		MainUI.addJComp(parent, this, "actionProgressMainLabel", gbc);
	}
}
