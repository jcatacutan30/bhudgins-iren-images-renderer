package iren.ui.controllers;

import java.awt.Container;
import java.awt.Insets;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.IJLog;
import hudgins.bobby.logging.JLog;
import iren.ui.MainUI;

public class LogTextArea extends JTextArea implements IJLog {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7596563215850127576L;
	
	private JScrollPane scroller;

	public LogTextArea (Container parent) {
		
		setBorder(new EmptyBorder(5, 5, 5, 5));
		setVisible(false);
		// setEnabled(false);
		
		scroller = new JScrollPane(this);
		scroller.setAutoscrolls(true);
		scroller.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		
		GBC gbc = new GBC();
		gbc.fill = GBC.BOTH;
		gbc.weightx = 1;
		gbc.weighty = 1;
		gbc.insets = new Insets(5, 5, 0, 5);
		
		MainUI.registerJComp(this, "logTextArea");
		MainUI.addJComp(parent, scroller, "logTextAreaScroll", gbc);
		
		JLog.addListener(this);
	}

	@Override
	public void receiveLog(String log) {
		
		String txt = getText();
		if (txt.length() == 0)
			setText(log);
		else
			setText(txt + System.lineSeparator() + log);
		
		scroller.getVerticalScrollBar().setValue(scroller.getVerticalScrollBar().getMaximum());
	}
}
