package iren.logic;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import JLog2.JLog;
import QueueProcess.ICallback;
import iren.dreco.DrecoReplicator;
import iren.entities.DownloadItem;
import iren.entities.Jig;
import iren.entities.PO;
import iren.ui.MainUI;
import iren.ui.sections.ProgressPanel;
import hudgins.bobby.data.BProp;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.KillSwitch;
import hudgins.bobby.process.KillSwitchException;

public class Facilitator implements Callable<Object> {
	
	private int UnusedVariable_SageServer;
	private int Mfg;
	private boolean IsCombi;
	
	private List<String> PoNumbers;
	private List<PO> Pos;
	
	private List<ChangeListener> listeners = new ArrayList<>();
	private BProgressMonitor bpm;
	

	private ExecutorService execService = Executors.newCachedThreadPool();
	private DownloadFacilitator dfac;

	public Facilitator(int unusedVariable_sageServer, int mfg, boolean isCombi,  String pos) {
		
		reset();
		
		UnusedVariable_SageServer = unusedVariable_sageServer;
		Mfg = mfg;
		IsCombi = isCombi;
		
		PoNumbers = Arrays.asList(pos.split("\\s+"));
		
		//
		// BProgressMonitor
		//
		bpm = new BProgressMonitor();
		bpm.addListener((ProgressPanel) MainUI.getJComp("progressPanel"));

		FloorManager.setBpm(bpm);
//		Downloader.setProgressMonitor(bpm);
		DrecoReplicator.setBPM(bpm);
		HighResReplicator.setProgressMonitor(bpm);
		Renderer.setProgressMonitor(bpm);

		ICallback icb = new ICallback() {
			public boolean downloadDone = false;
			public Collection<Throwable> dlErrors;
			@Override
			public void done(Collection<Throwable> errors) {
				downloadDone = true;
				dlErrors = errors;
			}
		};
		
		dfac = new DownloadFacilitator(execService, icb, bpm);
	}
	
	public void reset() {
		
		PoNumbers = new ArrayList<>();
		Pos = new ArrayList<>();
		
		if (bpm != null)
			bpm.reset();
		
		Jig.reset();
//		Downloader.reset();
		HighResReplicator.reset();
		Renderer.reset();
	}
	
	public void addListener(ChangeListener cl) {
		listeners.add(cl);
	}

	@SuppressWarnings("unchecked")
	@Override
	public Object call() throws Exception {
		
		int totalSteps = 5;
		if (!BProp.getBoolean("autoCleanupEnabled"))
			totalSteps = 4;
		
		bpm.updateMainStatus("Step 1 of " + totalSteps + " - Preparation");
		bpm.updateSubStatus("Fetching POs from database...");
		
		try {

			Callable<Object> clbl = new Callable<Object>() {
				@Override
				public Object call() throws Exception {
					return PO.getPos(PoNumbers, UnusedVariable_SageServer, bpm);
				}
			};
			
			Future<Object> ftr = BThread.addCompService(clbl);
			while (!ftr.isDone()) {
				BThread.sleepSeconds(1);
				if (KillSwitch.isOn()) {
					ftr.cancel(true);
					return kill();
				}
			}

			Pos = (List<PO>) ftr.get();
			
			
		} catch (Exception exc) {
			
			JLog.printStackTrace(exc);
			bpm.updateSubStatus("PO Fetch Error" + exc.getMessage());
			notifyListeners(exc);
		}
		
		if (Pos.size() == 0) {
			bpm.updateSubStatus("No POs Fetched. Please check po numbers");
			notifyListeners("NoPoResult");
			return null;
		}
		
		if (KillSwitch.isOn())
			return kill();

		
		//
		// RAW IMAGE DOWNLOADS
		//
		bpm.reset();
		bpm.updateMainStatus("Step 2 of " + totalSteps + " - Images Download / Dreco2 Replication");
		
		
		try {

			for (PO po : Pos) {
				if (BProp.getBoolean("drecoEnabled")
						&& po.isDrecoReplicated())
					bpm.incrementTotalProgress();
			}

			for (PO po : Pos) {

                // Check if SKU has a replicated image
                // Skip download
                String ext = (po.getSku().isFloating() ? "png" : "jpg");
                if (po.getSku().getProduct().equals("LB"))
                    ext = "png";
                Path replicationImgPath = Paths.get(BProp.get("replicationDir"), po.getSku().getSku() + "." + ext);
                if (po.getSku().isCustomCase())
                    replicationImgPath = Paths.get(BProp.get("replicationDir"), po.getSku().getSku() + "-" + po.getSrn() + ext);
                
                if (DownloadWorker.isHttpOrFileOk(replicationImgPath.toString())) {
                    po.getSku().setReplicatedImagePath(replicationImgPath);
                    JLog.info(po.getSku().getSku() + ": Replicated image found");
		            bpm.updateSubStatus(po.getSku().getSku() + ": Replicated image found");
                    bpm.incrementProgress();
                    continue;
                }

                // Check if SKU has a downloaded raw image
                // Skip download
                ext = (po.getSku().isFloating() ? "png" : "jpg");
                Path downloadImgPath = Paths.get(BProp.get("downloadDir"), po.getSku().getSku() + "." + ext);
                
                if (DownloadWorker.isHttpOrFileOk(downloadImgPath.toString())) {
                    po.getSku().setRawImagePath(downloadImgPath);
                    JLog.info(po.getSku().getSku() + ": Downloaded image found");
		            bpm.updateSubStatus(po.getSku().getSku() + ": Downloaded image found");
                    bpm.incrementProgress();
                    continue;
                }


				if (BProp.getBoolean("drecoEnabled")
						&& po.isDrecoReplicated()) {

					if (KillSwitch.isOn())
						return kill();

					DrecoReplicator.replicate(po);
					bpm.incrementProgress();
				}
				else {
					dfac.addToQueue(new DownloadItem(po.getSku(), po.getSrn()));
//					Downloader.addToQueue(po);
				}
			}
			
		} catch (Exception exc) {
			JLog.printStackTrace(exc);
		}

		while (!dfac.isDone()) {
			JLog.debug("Downloader still running. Waiting...");
			BThread.sleepSeconds(1);
			if (KillSwitch.isOn()) {
				dfac.stop();
				return kill();
			}
		}
		
		JLog.debug("Downloads completed. Checking for errors...");
		
//		Map<String, Exception> downloadErrors = Downloader.getErrors();
		Map<String, Throwable> downloadErrors = dfac.getDownloadErrors();
		for (Entry<String, Throwable> error : downloadErrors.entrySet()) {
			JLog.error(error.getKey() + " - " + error.getValue().getMessage());
			JLog.printStackTrace(error.getValue());
		}

//		for (Future<Object> f : Downloader.getFutures()) {
//			
//			try {
//				
//				f.get();
//				
//			} catch (ExecutionException ex1) {
//				
//				JLog.printStackTrace(ex1.getCause());
//				bpm.updateSubStatus("Downloader Error: " + System.lineSeparator() + ex1.getCause().getMessage());
//				
//			} catch (InterruptedException ex2) {
//				
//				JLog.printStackTrace(ex2);
//				bpm.updateSubStatus("Downloader Error: " + System.lineSeparator() + ex2.getMessage());
//			}
//		}
		
		bpm.updateSubStatus("Downloads Done");
		
		if (KillSwitch.isOn())
			return kill();
		
		System.gc();
		

		//
		// HIGHRES REPLICATION
		//
		bpm.reset();
		bpm.updateMainStatus("Step 3 of " + totalSteps + " Highres Replication");

		for (PO po : Pos) {
			
			if (downloadErrors.containsKey(po.getSku().getSku()))
				continue;

            String ext = (po.getSku().isFloating() ? "png" : "jpg");
			if (po.getSku().getProduct().equals("LB"))
                ext = "png";
            
            // Check if SKU has a replicated image
            // Skip download
            Path replicationImgPath = Paths.get(BProp.get("replicationDir"), po.getSku().getSku() + "." + ext);
            if (po.getSku().isCustomCase())
                replicationImgPath = Paths.get(BProp.get("replicationDir"), po.getSku().getSku() + "-" + po.getSrn() + ext);
            
            if (new File(replicationImgPath.toString()).exists()) {
                po.getSku().setReplicatedImagePath(replicationImgPath);
                JLog.info(po.getSku().getSku() + ": Replicated image found");
                bpm.updateSubStatus(po.getSku().getSku() + ": Replicated image found");
                bpm.incrementProgress();
                continue;
            }
			
			HighResReplicator.addToQueue(po, Mfg);
		}
		
		// Wait for replication to finish
		while (HighResReplicator.isRunning()) {
			BThread.sleepSeconds(1);
			if (KillSwitch.isOn()) {
				HighResReplicator.stop();
				return kill();
			}
		}
		
		Map<String, Exception> replicationErrors = HighResReplicator.getErrors();
		for (Entry<String, Exception> error : replicationErrors.entrySet()) {
			JLog.error(error.getKey() + " - " + error.getValue().getMessage());
			JLog.printStackTrace(error.getValue());
		}
		
		for (Future<Object> f : HighResReplicator.getFutures()) {
			
			try {
				
				f.get();
				
			} catch (ExecutionException ex1) {
				
				JLog.printStackTrace(ex1.getCause());
				bpm.updateSubStatus("Replication Error: " + System.lineSeparator() + ex1.getCause().getMessage());
				
			} catch (InterruptedException ex2) {
				
				JLog.printStackTrace(ex2);
				bpm.updateSubStatus("Replication Error: " + System.lineSeparator() + ex2.getMessage());
			}
		}
		
		bpm.updateSubStatus("Replication done");

		
		if (KillSwitch.isOn())
			return kill();


		bpm.reset();
		bpm.updateMainStatus("Step 4 of " + totalSteps + " Jigs Render");
		bpm.updateSubStatus("Rendering jigs...");
		
		String mfg = PO.pickerToCountryCode(Mfg);
		
		try {
			
			for (PO po : Pos) {
				if (!downloadErrors.containsKey(po.getSku().getSku())
						&& !replicationErrors.containsKey(po.getSku().getSku())) {					
					Jig.addPo(mfg, po, IsCombi);
				}
			}
			
			JLog.info(Jig.getTotalJigs() + " total jigs");
			
		} catch (Exception exc) {

			JLog.printStackTrace(exc);
			bpm.updateMainStatus("Jig Preparation Error");
			bpm.updateSubStatus(exc.getMessage());
			notifyListeners(exc);
			return null;
		}
		
		System.gc();
		
		//
		// RENDERING / JIG PLOT
		//
		for (String gc : Jig.getJigs().keySet()) {
			for (Jig jig : Jig.getJigs().get(gc))
				Renderer.addToQueue(jig);
		}
		
		// Wait for render to finish
		while (Renderer.isRunning()) {
			BThread.sleepSeconds(1);
			if (KillSwitch.isOn()) {
				Renderer.stop();
				return kill();
			}
		}
	
		for (Future<Object> f : Renderer.getFutures()) {
			
			try {
				
				f.get();
				
			} catch (ExecutionException ex1) {
				
				JLog.printStackTrace(ex1.getCause());
				bpm.updateMainStatus("Render Error");
				bpm.updateSubStatus(ex1.getCause().getMessage());
				notifyListeners(ex1.getCause());
				return null;
				
			} catch (InterruptedException ex2) {
				
				JLog.printStackTrace(ex2);
				bpm.updateMainStatus("Render Error");
				bpm.updateSubStatus(ex2.getMessage());
				notifyListeners(ex2);
				return null;
			}
			
		}		
		

		//
		// CLEAN UP
		//
		if (BProp.getBoolean("autoCleanupEnabled")) {
			
			bpm.updateMainStatus("Step 5 of " + totalSteps + " - Cleanup");
			bpm.updateSubStatus("Deleting temporary files...");
			FloorManager.clean();
		}
		
		bpm.updateMainStatus("Render Completed");
		bpm.updateSubStatus("");
		
		
		if (replicationErrors.size() > 0 || downloadErrors.size() > 0) {

			Map<String, String> errors = new HashMap<>();
			for (Entry<String, Throwable> err : downloadErrors.entrySet()) {
				errors.put(err.getKey(), "Download"
					+ System.lineSeparator() + err.getValue().getMessage());
			}
			
			for (Entry<String, Exception> err : replicationErrors.entrySet()) {
				if (errors.containsKey(err.getKey())) {
					errors.put(
						err.getKey(),
						errors.get(err.getKey()) + System.lineSeparator()
							+ "Replication" + System.lineSeparator()
							+ err.getValue().getMessage()
					);
				}
				else {
					errors.put(err.getKey(), err.getValue().getMessage());
				}
			}
			
			notifyListeners(errors);
		}
		else {
			
			notifyListeners("RenderDone");
		}
		
		reset();
		return null;
	}
	
	private Object kill()  {

		bpm.updateMainStatus("Stopped");
		bpm.updateSubStatus("Cleaning up");
		notifyListeners(new KillSwitchException());
		FloorManager.clean();
		return null;
	}
	
	private void notifyListeners(Object obj) {

		for (ChangeListener l : listeners)
			l.stateChanged(new ChangeEvent(obj));
	}
}
