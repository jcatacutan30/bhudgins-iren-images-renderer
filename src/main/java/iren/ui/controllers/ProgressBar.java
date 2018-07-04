package iren.ui.controllers;

import java.awt.Container;

import javax.swing.JProgressBar;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class ProgressBar extends JProgressBar {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7540339272644971861L;

	public ProgressBar (Container parent) {
		
		GBC gbc = new GBC();
		gbc.weightx = 0.8;
		gbc.fill = GBC.BOTH;
		
		MainUI.addJComp(parent, this, "progressBar", gbc);
	}
}
