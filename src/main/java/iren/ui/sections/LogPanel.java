package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import iren.ui.MainUI;
import iren.ui.controllers.LogTextArea;
import iren.ui.controllers.PoNumberTextArea;

public class LogPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2340070209371521856L;

	public LogPanel(Container parent) {
		
		setLayout(new GridBagLayout());
		
		new PoNumberTextArea(this);
		new LogTextArea(this);
		
		MainUI.addJComp(parent, this, "logPanel", BorderLayout.CENTER);
	}
}
