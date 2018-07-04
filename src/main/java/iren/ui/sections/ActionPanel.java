package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import iren.ui.MainUI;
import iren.ui.controllers.PoCategoryComboBox;
import iren.ui.controllers.PoTypeComboBox;
import iren.ui.controllers.SettingsButton;
import iren.ui.controllers.StartButton;

public class ActionPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2823035295472109785L;

	public ActionPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(10, 0, 10, 0));
		setPreferredSize(new Dimension(getWidth(), 40));
		
		new PoCategoryComboBox(this);
		new PoTypeComboBox(this);
		new SettingsButton(this);
		new StartButton(this);
		
		MainUI.addJComp(parent, this, "actionPanel", BorderLayout.SOUTH);
	}
}
