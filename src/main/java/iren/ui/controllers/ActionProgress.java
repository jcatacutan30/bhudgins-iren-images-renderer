package iren.ui.controllers;

import java.awt.Container;
import java.awt.Insets;

import javax.swing.JProgressBar;

import org.apache.commons.lang3.SystemUtils;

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
		gbc.insets = new Insets(0, 5, 0, 5);
		if (SystemUtils.IS_OS_WINDOWS)
			gbc.insets = new Insets(5, 5, 5, 5);
		
		MainUI.addJComp(parent, this, "actionProgress", gbc);
	}
}
