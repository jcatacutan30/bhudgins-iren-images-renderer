package iren.ui.controllers;

import java.awt.Container;

import javax.swing.JCheckBox;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class CombiCheckBox extends JCheckBox {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1053151691674081690L;

	public CombiCheckBox(Container parent) {
		
		super("Combi");

		setSelected(true);
		
		GBC gbc = new GBC(4, 0);
		gbc.fill = GBC.NONE;
		gbc.insets.bottom = 2;
		gbc.insets.left = -5;
		
		MainUI.addJComp(parent, this, "combiCheckBox", gbc);
	}
}
