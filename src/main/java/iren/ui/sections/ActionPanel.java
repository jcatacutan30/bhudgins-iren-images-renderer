package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import iren.ui.MainUI;
import iren.ui.controllers.CombiCheckBox;
import iren.ui.controllers.OutputButton;
import iren.ui.controllers.PickerComboBox;
import iren.ui.controllers.RefreshButton;
import iren.ui.controllers.SettingsButton;
import iren.ui.controllers.StartButton;
import iren.ui.controllers.StopButton;

public class ActionPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2823035295472109785L;

	public ActionPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(15, 5, 15, 5));
		setPreferredSize(new Dimension(getWidth(), 45));
		
		new OutputButton(this);
		new SettingsButton(this);
		
		new PickerComboBox(this);
		new CombiCheckBox(this);
		
		new StartButton(this);
		new StopButton(this);
		new RefreshButton(this);
		
		MainUI.addJComp(parent, this, "actionPanel", BorderLayout.SOUTH);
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
