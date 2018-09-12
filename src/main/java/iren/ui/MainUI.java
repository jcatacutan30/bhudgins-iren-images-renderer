package iren.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.imageio.ImageIO;


import hudgins.bobby.UI.AbstractMainUi;
import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import iren.ui.sections.ActionPanel;
import iren.ui.sections.LogPanel;
import iren.ui.sections.OptionsPanel;

public class MainUI extends AbstractMainUi {

	/**
	 * 
	 */
	private static final long serialVersionUID = 904208402458521466L;

	public MainUI() {
		
		setTitle("Iren v" + BProp.get("applicationVersion"));
		setLayout(new BorderLayout());
		setMinimumSize(new Dimension(300, 300));
		
		try {
			Image img = ImageIO.read(getClass().getResourceAsStream("/icon.png"));
			setIconImage(img);
			
		} catch (Exception exc) {
			JLog.error("Unable to change application icon");
			JLog.error(exc.getMessage());
		}
		
		new OptionsPanel(this);
		new LogPanel(this);
		new ActionPanel(this);
		
		addListeners();

		Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
		setLocation(dim.width/2-getSize().width/2, dim.height/2-getSize().height/2);
	}
	
	public void setControlsEnabled(boolean enabled) {

		MainUI.getJComp("startButton").setEnabled(enabled);
		MainUI.getJComp("settingsButton").setEnabled(enabled);
		MainUI.getJComp("poNumberTextArea").setEnabled(enabled);
		MainUI.getJComp("amalgamatedPoCheckBox").setEnabled(enabled);
		MainUI.getJComp("poCountryComboBox").setEnabled(enabled);
		MainUI.getJComp("poLocationComboBox").setEnabled(enabled);
		MainUI.getJComp("combiCheckBox").setEnabled(enabled);
	}
	
	private void addListeners() {
		addWindowListener(new WindowListener() {

			@Override
			public void windowOpened(WindowEvent e) {
				MainUI.getJComp("poCountryComboBox").requestFocus();
			}

			@Override
			public void windowClosing(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowClosed(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowIconified(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowDeiconified(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowActivated(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowDeactivated(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}
			
		});
	}
}
