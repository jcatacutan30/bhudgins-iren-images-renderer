package iren.ui.controllers;

import java.awt.Container;
import java.awt.Insets;

import javax.swing.JComboBox;

import org.apache.commons.lang3.SystemUtils;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class PoCategoryComboBox extends JComboBox<String> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 9161891937450685874L;

	public PoCategoryComboBox(Container parent) {
		
		addItem("Amalgamated");
		addItem("Po Number");

		Insets insets = new Insets(0, 0, 0, 0);
		if (SystemUtils.IS_OS_WINDOWS)
			insets = new Insets(0, 5, 0, 5);
		
		GBC gbc = new GBC(1, 0);
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "poCategoryComboBox", gbc);
	}
}
