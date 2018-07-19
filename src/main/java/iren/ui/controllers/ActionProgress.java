package iren.ui.controllers;

import java.awt.Container;
import javax.swing.JProgressBar;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class ActionProgress extends JProgressBar {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8512122554244986595L;

	public ActionProgress(Container parent) {

		GBC gbc = new GBC(0, 1);
		gbc.fill = GBC.HORIZONTAL;
		gbc.weightx = 1;
		
		MainUI.addJComp(parent, this, "actionProgress", gbc);
	}
}
