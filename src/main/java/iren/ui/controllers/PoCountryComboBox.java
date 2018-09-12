package iren.ui.controllers;

import java.awt.Container;
import java.awt.Insets;

import javax.swing.JComboBox;

import org.apache.commons.lang3.SystemUtils;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class PoCountryComboBox extends JComboBox<String> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -6465384729131467319L;

	public PoCountryComboBox(Container parent) {

		addItem("UK");
		addItem("PH");
		addItem("FL");

		Insets insets = new Insets(0, 0, 0, 0);
		if (SystemUtils.IS_OS_WINDOWS)
			insets = new Insets(0, 5, 0, 5);
		
		GBC gbc = new GBC();
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "poCountryComboBox", gbc);
	}
}
