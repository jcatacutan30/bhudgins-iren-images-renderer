package iren.ui.controllers;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.apache.commons.lang3.SystemUtils;

import hudgins.bobby.UI.BDialog;
import hudgins.bobby.UI.GBC;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.KillSwitch;
import hudgins.bobby.process.KillSwitchException;
import iren.logic.Facilitator;
import iren.ui.MainUI;
import iren.ui.sections.ActionSub2Panel;

public class StartButton extends JButton implements ActionListener, ChangeListener {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7054169496335883682L;

	public StartButton(Container parent) {

		Image icon = null;
		Image iconHover = null;
		
		try {
			icon = ImageIO.read(getClass().getResourceAsStream("/button-play.png"));
			iconHover = ImageIO.read(getClass().getResourceAsStream("/button-play-hover.png"));
		} catch (IOException e) {}
		
		if (icon != null && iconHover != null) {
			
			Image img = icon.getScaledInstance(15, 15, Image.SCALE_SMOOTH);
			setIcon(new ImageIcon(img));
	
			Image imgHover = iconHover.getScaledInstance(15, 15, Image.SCALE_SMOOTH);
			setRolloverIcon(new ImageIcon(imgHover));
		}
		else {
			setText("G");
		}
		
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setToolTipText("Start Render");
		
		setOpaque(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		
		Insets insets = new Insets(0, 0, 0, 0);
		if (SystemUtils.IS_OS_WINDOWS)
			insets = new Insets(0, 5, 0, 5);
		
		addActionListener(this);
		
		GBC gbc = new GBC(4, 0);
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "startButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {

		PoNumberTextArea pnta = (PoNumberTextArea) MainUI.getJComp("poNumberTextArea");
		if (pnta.getText().length() == 0) {
			JOptionPane.showMessageDialog(this,
				"Please enter atleast 1 PO number", "Check Input", JOptionPane.WARNING_MESSAGE);
			return;
		}
		
		((MainUI) MainUI.frame).setControlsEnabled(false);
		MainUI.getJComp("poNumberTextArea").setVisible(false);
		MainUI.getJComp("progressPanel").setVisible(true);
		((LogTextArea) MainUI.getJComp("logTextArea")).setText("");
		
		PoCategoryComboBox pccb = (PoCategoryComboBox) MainUI.getJComp("poCategoryComboBox");
		PoTypeComboBox ptcb = (PoTypeComboBox) MainUI.getJComp("poTypeComboBox");
		PoLocationComboBox plcb = (PoLocationComboBox) MainUI.getJComp("poLocationComboBox");

		KillSwitch.turnOff();
		ActionSub2Panel.showButton("stop");
		
		Facilitator fac = new Facilitator(
			(String) pccb.getSelectedItem(),
			(String) ptcb.getSelectedItem(),
			(String) plcb.getSelectedItem(),
			pnta.getText()
		);
		
		fac.addListener(this);
		BThread.addCompService(fac);
	}

	@Override
	public void stateChanged(ChangeEvent e) {
		
		if (e.getSource() instanceof KillSwitchException) {
			
			JOptionPane.showMessageDialog(this, "Render stopped",
				"Stopped", JOptionPane.INFORMATION_MESSAGE);
			ActionSub2Panel.showButton("refresh");
		}
		
		else if (e.getSource() instanceof Throwable) {
			
			Throwable tbl = (Throwable) e.getSource();
			JOptionPane.showMessageDialog(this, tbl.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			ActionSub2Panel.showButton("refresh");
		}
		
		else if (e.getSource() instanceof Map) {
			
			String msg = "Render finished with errors" + System.lineSeparator();
			
			@SuppressWarnings("unchecked")
			Map<String, String> errors = (Map<String, String>) e.getSource();
			for(Entry<String, String> err : errors.entrySet()) {
				msg += System.lineSeparator() + err.getKey()
					+ System.lineSeparator() + err.getValue()
					+ System.lineSeparator();
			}
		
			BDialog bd = new BDialog(MainUI.frame,
				"Render Complete", msg);
			bd.setVisible(true);
			ActionSub2Panel.showButton("refresh");
		}
		
		else if (e.getSource() instanceof String) {
			
			String result = e.getSource().toString();
			
			if (result.equals("RenderDone")) {

				JOptionPane.showMessageDialog(this, 
					"Render finished without errors", "Render Complete", JOptionPane.INFORMATION_MESSAGE);
				ActionSub2Panel.showButton("refresh");
				
			}
			else if (result.equals("NoPoResult")) {

				ActionSub2Panel.refresh();
				JOptionPane.showMessageDialog(this,
					"No result for input PO. Please double check PO Numbers", "No Result", JOptionPane.ERROR_MESSAGE);
				ActionSub2Panel.refresh();
			}
		}
	}
}
