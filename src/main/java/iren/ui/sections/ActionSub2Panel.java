package iren.ui.sections;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;
import iren.ui.controllers.OutputButton;
import iren.ui.controllers.PoLocationComboBox;
import iren.ui.controllers.RefreshButton;
import iren.ui.controllers.SettingsButton;
import iren.ui.controllers.StartButton;
import iren.ui.controllers.StopButton;

public class ActionSub2Panel extends JPanel {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -943756244676001076L;

	public ActionSub2Panel(Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(0, 0, 0, 0));
		setPreferredSize(new Dimension(getWidth(), 40));
		
		panelLabel();
		new PoLocationComboBox(this);
		new OutputButton(this);
		new SettingsButton(this);
		new StartButton(this);
		new StopButton(this);
		new RefreshButton(this);
		
		GBC gbc = new GBC(0, 1);
		MainUI.addJComp(parent, this, "actionSub2Panel", gbc);
		
	}
	
	private void panelLabel() {
		
		JLabel lbl = new JLabel("Location: ");
		
		GBC gbc = new GBC();
		MainUI.addJComp(this, lbl, "actionSub2Label", gbc);
	}

	
	public static void showButton(String btn) {
		
		MainUI.getJComp("startButton").setVisible(false);
		MainUI.getJComp("stopButton").setVisible(false);
		MainUI.getJComp("refreshButton").setVisible(false);
		
		if (btn.equals("start"))
			MainUI.getJComp("startButton").setVisible(true);
		else if (btn.equals("stop"))
			MainUI.getJComp("stopButton").setVisible(true);
		else if (btn.equals("refresh"))
			MainUI.getJComp("refreshButton").setVisible(true);
	}
	
	public static void refresh() {
		
		((MainUI) MainUI.frame).setControlsEnabled(true);
		MainUI.getJComp("poNumberTextArea").setVisible(true);
		MainUI.getJComp("progressPanel").setVisible(false);
		showButton("start");
	}

}
