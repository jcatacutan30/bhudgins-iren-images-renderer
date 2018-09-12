package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;
import iren.ui.controllers.AmalgamatedPoCheckBox;
import iren.ui.controllers.CombiCheckBox;
import iren.ui.controllers.PoCountryComboBox;
import iren.ui.controllers.PoLocationComboBox;

public class OptionsPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2639432623947324574L;

	public OptionsPanel(Container parent) {

		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(15, 5, 10, 5));
		setPreferredSize(new Dimension(getWidth(), 35));
		
		new PoCountryComboBox(this);
		new AmalgamatedPoCheckBox(this);
		
		GBC gbcSep = new GBC(2, 0);
		gbcSep.weightx = 1;
		MainUI.addJComp(this, new JSeparator(SwingConstants.VERTICAL), "optionsSeparator", gbcSep);
		
		new PoLocationComboBox(this);
		new CombiCheckBox(this);
		
		
		MainUI.addJComp(parent, this, "optionsPanel", BorderLayout.NORTH);
	}
}
