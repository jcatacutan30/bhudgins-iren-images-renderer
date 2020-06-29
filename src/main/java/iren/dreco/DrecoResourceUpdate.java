package iren.dreco;

import java.util.ArrayList;
import java.util.concurrent.Callable;

import javax.swing.JOptionPane;

import dreco.resource.ResourceDownloadError;
import dreco.resource.ResourceManager;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import iren.ui.MainUI;
import iren.ui.SettingsUI;
import iren.ui.UpdateUI;
import iren.ui.sections.UpdatePanel;

public class DrecoResourceUpdate {
	
	private static void showUpdateUI(boolean show) {

		SettingsUI.self.setEnabled(!show);
		
		UpdateUI updateUI = new UpdateUI();
		updateUI.setVisible(show);
	}

	public static void update() {
		
		showUpdateUI(true);
		
		BThread.addCompService(new Callable<Object>() {

			@Override
			public Object call() throws Exception {
				
				if (!ResourceManager.haveUpdates()) {
					MainUI.showMessage("Resource Update",
							"Resources are up-to-date",
							JOptionPane.INFORMATION_MESSAGE);
					showUpdateUI(false);
					return null;
				}
				
				ResourceManager.update(getProgressMonitor());
				
				return null;
			}
			
		});
	}
	
	public static IBProgressMonitor getProgressMonitor() {

		UpdatePanel updatePanel = (UpdatePanel) MainUI.getJComp("updatePanel");
		
		return new IBProgressMonitor() {

			@Override
			public void progressed(int pro, int totPro) {
				updatePanel.setProgress(pro, totPro);
			}

			@Override
			public void done() {
				
				MainUI.showMessage("Resource Update",
						"Resources have been updated", JOptionPane.INFORMATION_MESSAGE);
				
				showUpdateUI(false);
			}
			
			@SuppressWarnings("unchecked")
			@Override
			public void done(Object obj) {
				
				if (obj instanceof Exception) {
					error((Exception) obj);
					return;
				}
				
				ArrayList<ResourceDownloadError> errors = new ArrayList<>();
				
				if (obj instanceof ArrayList<?>)
					errors = (ArrayList<ResourceDownloadError>) obj;
				
				if (errors.size() > 0) {
					
					StringBuffer sb = new StringBuffer("The following errors occured:");
					sb.append(System.lineSeparator());
					
					for (ResourceDownloadError err : errors) {
						sb.append(System.lineSeparator());
						sb.append(err.getResource().getUniqueName() + " - " + err.getMessage());
					}
					
					MainUI.showMessage("Error", sb.toString(), JOptionPane.ERROR_MESSAGE);
					showUpdateUI(false);
					
					return;
				}
				else {
					
					done();
				}

			}
			
			@Override
			public void updateMainStatus(String status) {
				updatePanel.setText(status);
			}

			@Override
			public void updateSubStatus(String status) {
				updatePanel.setSubText(status);
			}
			
			@Override
			public void error(Exception exception) {
				
				MainUI.showMessage("Resource Update",
						exception.getMessage(), JOptionPane.INFORMATION_MESSAGE);
				
				showUpdateUI(false);
			}
			
		};
	}
}
