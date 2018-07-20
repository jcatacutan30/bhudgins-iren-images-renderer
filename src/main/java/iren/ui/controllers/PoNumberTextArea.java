package iren.ui.controllers;

import java.awt.Container;
import java.awt.Insets;

import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.BTextArea;
import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class PoNumberTextArea extends BTextArea {

	/**
	 * 
	 */
	private static final long serialVersionUID = -4291447686523916159L;
	
	public PoNumberTextArea(Container parent) {
		
		super("Enter PO numbers\nor Amalgamated PO numbers (HPT ID)\n\nPlease input one PO number per line");
		
		setBorder(new EmptyBorder(5, 5, 5, 5));
		/* setText("823427" + System.lineSeparator() + 
				"823425" + System.lineSeparator() +
				"823465" + System.lineSeparator() +
				"823430" + System.lineSeparator() +
				"823456" + System.lineSeparator() +
				"823445" + System.lineSeparator() +
				"823410" + System.lineSeparator() +
				"823411"); */
			
		GBC gbc = new GBC();
		gbc.fill = GBC.BOTH;
		gbc.weightx = 1;
		gbc.weighty = 1;
		gbc.insets = new Insets(5, 5, 0, 5);
		
		MainUI.addJComp(parent, this, "poNumberTextArea", gbc);
	}
}
