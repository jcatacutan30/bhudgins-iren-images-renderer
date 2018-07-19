package iren.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.WindowEvent;

import javax.swing.JDialog;
import iren.ui.sections.SettingsPanel;

public class SettingsUI extends JDialog {

	/**
	 * 
	 */
	private static final long serialVersionUID = 6716058830019511044L;
	
	public static SettingsUI self;

	public SettingsUI() {
		
		super(MainUI.frame, true);

		setTitle("Iren - Settings");
		setLayout(new BorderLayout());
		setMinimumSize(new Dimension(400, 300));
		
		addWindowListener(new java.awt.event.WindowAdapter() {
		    @Override
		    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
		    	((MainUI) MainUI.frame).setControlsEnabled(true);
		    }
		});
		
		new SettingsPanel(this);
		
		Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
		setLocation(dim.width/2-getSize().width/2, dim.height/2-getSize().height/2);
		
		self = this;
	}
	
	public void close() {
		setVisible(false);
        dispatchEvent(new WindowEvent(
            this, WindowEvent.WINDOW_CLOSING));
	}
}
