package iren.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;

import hudgins.bobby.UI.AbstractMainUi;
import iren.ui.sections.ActionPanel;
import iren.ui.sections.LogPanel;

public class MainUI extends AbstractMainUi {

	/**
	 * 
	 */
	private static final long serialVersionUID = 904208402458521466L;

	public MainUI() {
		
		setTitle("Iren - Images Renderer");
		setLayout(new BorderLayout());
		setMinimumSize(new Dimension(300, 300));
		
		new LogPanel(this);
		new ActionPanel(this);
	}
	
	public void setControlsEnabled(boolean enabled) {

		MainUI.getJComp("startButton").setEnabled(enabled);
		MainUI.getJComp("settingsButton").setEnabled(enabled);
		MainUI.getJComp("poNumberTextArea").setEnabled(enabled);
		MainUI.getJComp("poCategoryComboBox").setEnabled(enabled);
		MainUI.getJComp("poTypeComboBox").setEnabled(enabled);
	}
}
