package iren.ui.sections;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;
import iren.ui.controllers.PoCategoryComboBox;
import iren.ui.controllers.PoTypeComboBox;

public class ActionSub1Panel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = 2458992034369428123L;

	public ActionSub1Panel(Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(0, 0, 0, 0));
		setPreferredSize(new Dimension(getWidth(), 40));
		
		panelLabel();
		new PoCategoryComboBox(this);
		new PoTypeComboBox(this);
		
		GBC gbc = new GBC();
		MainUI.addJComp(parent, this, "actionSub1Panel", gbc);
	}
	
	private void panelLabel() {
		
		JLabel lbl = new JLabel("PO: ");
		
		GBC gbc = new GBC();
		MainUI.addJComp(this, lbl, "actionSub1PanelLabel", gbc);
	}
}
