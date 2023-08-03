package iren.ui.controllers;

import java.awt.Container;
import java.awt.Cursor;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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

import JLog2.JLog;
import bhi.BHI;
import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.BProp;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.KillSwitch;
import hudgins.bobby.process.KillSwitchException;
import iren.entities.PO;
import iren.logic.Facilitator;
import iren.ui.MainUI;
import iren.ui.sections.ActionPanel;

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
			
			Image img = icon.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
			setIcon(new ImageIcon(img));
	
			Image imgHover = iconHover.getScaledInstance(20, 20, Image.SCALE_SMOOTH);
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
		
		GBC gbc = new GBC(6, 0);
		gbc.insets = insets;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "startButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		BHI.log("Start Render Button Click");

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
		
		CombiCheckBox ccb = (CombiCheckBox) MainUI.getJComp("combiCheckBox");
//		SageServerComboBox sageServerCb = (SageServerComboBox) MainUI.getJComp("sageServerComboBox");
		PickerComboBox pickerCb = (PickerComboBox) MainUI.getJComp("pickerComboBox");

		KillSwitch.turnOff();
		ActionPanel.showButton("stop");
		
//		int unusedVariable_sageServer = PO.sageServerFromString((String) sageServerCb.getSelectedItem());
		int unusedVariable_sageServer = 1;
		int picker = PO.pickerFromString((String) pickerCb.getSelectedItem());
		
		Facilitator fac = new Facilitator(unusedVariable_sageServer,
				picker, ccb.isSelected(), pnta.getText());
		
		fac.addListener(this);
		BThread.addCompService(fac);
	}

	@Override
	public void stateChanged(ChangeEvent e) {
		
		if (e.getSource() instanceof KillSwitchException) {
			
			JOptionPane.showMessageDialog(this, "Render stopped",
				"Stopped", JOptionPane.INFORMATION_MESSAGE);
			ActionPanel.showButton("refresh");
		}
		
		else if (e.getSource() instanceof Throwable) {
			
			Throwable tbl = (Throwable) e.getSource();
			JOptionPane.showMessageDialog(this, tbl.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			ActionPanel.showButton("refresh");
		}
		
		else if (e.getSource() instanceof Map) {
			
			String msg = "Render finished with errors" + System.lineSeparator();
			
			@SuppressWarnings("unchecked")
			Map<String, String> errors = (Map<String, String>) e.getSource();
            String skuErrors = "";
			for(Entry<String, String> err : errors.entrySet()) {
				msg += System.lineSeparator() + err.getKey()
					+ System.lineSeparator() + err.getValue()
					+ System.lineSeparator();
                skuErrors += err.getKey() + System.lineSeparator();
			}
            
		
			JOptionPane.showMessageDialog(this, msg, "Render Complete", JOptionPane.WARNING_MESSAGE);
			ActionPanel.showButton("refresh");

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");  
            LocalDateTime now = LocalDateTime.now();  

            Path downloadDir = Paths.get(BProp.get("downloadDir"));
            JLog.debug(downloadDir.toString());

            Path missingSKUsPath = Paths.get(downloadDir.getParent().toString(), "missing-skus",
                dtf.format(now) + "_missing_sku.log");

            JLog.debug("Writing SKU errors to " + missingSKUsPath.toString());
            
            if (missingSKUsPath.getParent() != null) {
                if (Files.notExists(missingSKUsPath.getParent())){
                    try {
                        Files.createDirectories(missingSKUsPath.getParent());
                    } catch (IOException e1) {
                        e1.printStackTrace();
                    }
                }
            }
            
            if (!Files.exists(missingSKUsPath)){
                try {
                    Files.createFile(missingSKUsPath);
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
                
            JLog.error("SKU Errors" + System.lineSeparator() + skuErrors);
            
            try (BufferedWriter writer = Files.newBufferedWriter(missingSKUsPath,
            StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
                writer.append("Missing SKUs:" + System.lineSeparator()
                    + skuErrors + System.lineSeparator());
                writer.close();
            } catch (IOException e1) {
                e1.printStackTrace();
            }
		}
		
		else if (e.getSource() instanceof String) {
			
			String result = e.getSource().toString();
			
			if (result.equals("RenderDone")) {

				JOptionPane.showMessageDialog(this, 
					"Render finished without errors", "Render Complete", JOptionPane.INFORMATION_MESSAGE);
				ActionPanel.showButton("refresh");
				
			}
			else if (result.equals("NoPoResult")) {

				ActionPanel.refresh();
				JOptionPane.showMessageDialog(this,
					"No result for input PO. Please double check PO Numbers", "No Result", JOptionPane.ERROR_MESSAGE);
				ActionPanel.refresh();
			}
		}
	}
}
