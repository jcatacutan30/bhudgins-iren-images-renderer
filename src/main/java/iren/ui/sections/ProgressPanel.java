package iren.ui.sections;

import java.awt.Container;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import hudgins.bobby.process.IBProgressMonitor;
import iren.ui.MainUI;
import iren.ui.controllers.ActionProgress;
import iren.ui.controllers.ActionProgressMainLabel;
import iren.ui.controllers.LogTextArea;

public class ProgressPanel extends JPanel implements IBProgressMonitor {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8098121602089976968L;
	
	private ActionProgress ap;
	private ActionProgressMainLabel apml;
	private LogTextArea lta;
	// private ActionProgressSubLabel apsl;

	public ProgressPanel(Container parent) {
		
		setVisible(false);
		setLayout(new GridBagLayout());

		apml = new ActionProgressMainLabel(this);
		ap = new ActionProgress(this);
		lta = new LogTextArea(this);
		// apsl = new ActionProgressSubLabel(this);
		
		GBC gbc = new GBC();
		gbc.fill = GBC.BOTH;
		gbc.weightx = 1;
		gbc.weighty = 1;
		gbc.insets = new Insets(-10, 5, 0, 5);
		
		MainUI.addJComp(parent, this, "progressPanel", gbc);
	}
	
	@Override
	public void updateMainStatus(String status) {
		
		apml.setText(status);
		appendLog("");
		appendLog(status);
	}
	
	@Override
	public void updateSubStatus(String status) {
		appendLog(status);
	}
	
	private void appendLog(String log) {
		
		if (lta.getText().length() == 0) {
			if (log.length() == 0)
				return;
		}

		String ls = System.lineSeparator();
		if (lta.getText().length() == 0)
			ls = "";
		
		lta.setText(lta.getText() + ls + log);
		lta.scrollToBottom();
	}
	
	@Override
	public void progressed(int pro, int totPro) {
		ap.setMaximum(totPro);
		ap.setValue(pro);
	}
	
	@Override
	public void done() {
		
	}
}
