package iren.ui.controllers;

import java.awt.Container;

import javax.swing.JCheckBox;
import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class AmalgamatedPoCheckBox extends JCheckBox{

	/**
	 * 
	 */
	private static final long serialVersionUID = 7593587372903120536L;

	public AmalgamatedPoCheckBox(Container parent) {
		
		super("AMG");
		
		setSelected(true);
		
		GBC gbc = new GBC(1, 0);
		gbc.fill = GBC.NONE;
		gbc.insets.bottom = 2;
		gbc.insets.left = -5;
		gbc.insets.right = -5;
		gbc.weightx = 1;
		gbc.anchor = GBC.WEST;
		
		MainUI.addJComp(parent, this, "amalgamatedPoCheckBox", gbc);
	}
}
