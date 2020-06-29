package iren.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;

import iren.dreco.DrecoResourceUpdate;

public class UpdateButton extends JButton implements ActionListener {

	private static final long serialVersionUID = -4680565172593297295L;

	public UpdateButton(Container parent) {
		
		super("Update Resources");
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		DrecoResourceUpdate.update();
	}
}
