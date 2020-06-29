package iren.ui.sections;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.GridBagLayout;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

import JLog2.JLog;


public class UpdatePanel extends JPanel {
	
	private static final long serialVersionUID = 3016045941769767599L;
	
	private JProgressBar progressBar = new JProgressBar();
	private JLabel status = new JLabel();
	private JLabel subStatus = new JLabel();
	private JLabel gif = new JLabel();

	public UpdatePanel (Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(10, 10, 10, 10));

		gif.setText("Please wait...");
		
		try {
			
			URL url = MainUI.frame.getClass().getResource("/BananaDance.gif");
			gif.setIcon(new ImageIcon(url));
			gif.setText("");
			
		} catch (Exception exc) { JLog.printStackTrace(exc); }
		
		gif.setHorizontalAlignment(SwingConstants.CENTER);
		status.setHorizontalAlignment(SwingConstants.CENTER);
		subStatus.setHorizontalAlignment(SwingConstants.CENTER);
		
		GBC gifGBC = new GBC();
		gifGBC.setWeight(1, 1);
		gifGBC.setAnchor(GBC.CENTER);
		MainUI.addJComp(this, gif, "bananaDance", gifGBC);
		
		GBC statusGBC = new GBC(0, 1);
		statusGBC.setWeight(1, 0);
		statusGBC.setAnchor(GBC.CENTER);
		MainUI.addJComp(this, status, "updateStatus", statusGBC);
		
		GBC subStatusGBC = new GBC(0, 2);
		subStatusGBC.setWeight(1, 0);
		subStatusGBC.setAnchor(GBC.CENTER);
		MainUI.addJComp(this, subStatus, "updateSubStatus", subStatusGBC);
		
		GBC barGBC = new GBC(0, 3);
		barGBC.setWeight(1, 0);
		MainUI.addJComp(this, progressBar, "updateProgressBar", barGBC);
		
		MainUI.addJComp(parent, this, "updatePanel", BorderLayout.CENTER);
		
		setProgress("Updating Resources", "Please wait...", 3, 9);
		
	}
	
	public void setText(String txt) {
		status.setText("<html><center>" + txt + "</center></html>");
	}
	
	public void setSubText(String txt) {
		subStatus.setText("<html><center>" + txt + "</center></html>");
	}
	
	public void setProgress(int progress, int total) {
		progressBar.setMaximum(total);
		progressBar.setValue(progress);
	}
	
	public void setProgress(String status, String subStatus, int progress, int total) {
		setText(status);
		setSubText(subStatus);
		setProgress(progress, total);
	}

}
