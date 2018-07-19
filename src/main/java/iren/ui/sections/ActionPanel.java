package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import iren.ui.MainUI;

public class ActionPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2823035295472109785L;

	public ActionPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(10, 0, 10, 0));
		setPreferredSize(new Dimension(getWidth(), 70));
		
		new ActionSub1Panel(this);
		new ActionSub2Panel(this);
		
		MainUI.addJComp(parent, this, "actionPanel", BorderLayout.SOUTH);
	}
}
