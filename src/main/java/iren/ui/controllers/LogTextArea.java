package iren.ui.controllers;

import java.awt.Adjustable;
import java.awt.Container;
import java.awt.Insets;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;

import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;

import hudgins.bobby.UI.GBC;
import iren.ui.MainUI;

public class LogTextArea extends JTextArea {

	/**
	 * 
	 */
	private static final long serialVersionUID = -7596563215850127576L;
	
	private JScrollPane scroller;

	public LogTextArea (Container parent) {
		
		setBorder(new EmptyBorder(5, 5, 5, 5));
		setLineWrap(true);
		setWrapStyleWord(true);
		setEditable(false);
		
		
		scroller = new JScrollPane(this);
		scroller.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

		GBC gbc = new GBC(0, 2);
		gbc.fill = GBC.BOTH;
		gbc.weightx = 1;
		gbc.weighty = 1;
		gbc.insets = new Insets(5, 5, 0, 5);
		
		MainUI.registerJComp(this, "logTextArea");
		MainUI.addJComp(parent, scroller, "logTextAreaScroll", gbc);
	}
	
	public void scrollToBottom() {
		
	    JScrollBar verticalBar = this.scroller.getVerticalScrollBar();
	    AdjustmentListener downScroller = new AdjustmentListener() {
	        @Override
	        public void adjustmentValueChanged(AdjustmentEvent e) {
	            Adjustable adjustable = e.getAdjustable();
	            adjustable.setValue(adjustable.getMaximum());
	            verticalBar.removeAdjustmentListener(this);
	        }
	    };
	    verticalBar.addAdjustmentListener(downScroller);
	}
}
