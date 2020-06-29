package iren.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import javax.swing.JDialog;

import dreco.resource.ResourceManager;
import iren.ui.sections.UpdatePanel;

public class UpdateUI extends JDialog {

	private static final long serialVersionUID = -1794114454162307723L;
	
	public static UpdateUI self;

	public UpdateUI() {

		super(SettingsUI.self, false);

		setTitle("Iren - Resources Update");
		setLayout(new BorderLayout());
		setMinimumSize(new Dimension(300, 200));
		
		addWindowListener(new java.awt.event.WindowAdapter() {
		    @Override
		    public void windowClosing(java.awt.event.WindowEvent windowEvent) {
				SettingsUI.self.setEnabled(true);
				ResourceManager.stopUpdate();
		    }
		});
		
		Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
		setLocation(dim.width/2-getSize().width/2, dim.height/2-getSize().height/2);
		
		new UpdatePanel(this);
		
		self = this;
	}
}
