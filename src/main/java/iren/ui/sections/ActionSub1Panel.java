package iren.ui.sections;

import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import iren.ui.controllers.PoCategoryComboBox;
import iren.ui.controllers.PoTypeComboBox;

public class ActionSub1Panel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2458992034369428123L;

	setLayout(new GridBagLayout());
	setBorder(new EmptyBorder(10, 0, 10, 0));
	setPreferredSize(new Dimension(getWidth(), 40));
	
	new PoCategoryComboBox(this);
	new PoTypeComboBox(this);
}
