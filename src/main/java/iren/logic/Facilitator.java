package iren.logic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import iren.entities.Jig;
import iren.entities.PO;
import iren.entities.Sku;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;

public class Facilitator implements Callable<Object> {
	
	private int PoType;
	private List<String> PoNumbers;
	private List<PO> Pos;
	private List<ChangeListener> listeners = new ArrayList<>();

	public Facilitator(String poCategory, String poType, String pos) {
		
		reset();

		if (poType.equals("FL"))
			PoType = PO.TYPE_FL;
		else if (poType.equals("UK"))
			PoType = PO.TYPE_UK;
		else
			PoType = PO.TYPE_PH;
		
		if (poCategory.equals("Amalgamated"))
			PoType -= 3;
		
		PoNumbers = Arrays.asList(pos.split("\\s+"));
	}
	
	public void reset() {
		
		PoNumbers = new ArrayList<>();
		Pos = new ArrayList<>();
		Jig.reset();
	}
	
	public void addListener(ChangeListener cl) {
		listeners.add(cl);
	}

	@Override
	public Object call() throws Exception {
	
		JLog.debug("Fetching POs...");
		try {
			Pos = PO.getPos(PoNumbers, PoType);
		} catch (Exception exc) {
			JLog.error("PO Fetch Error: " + exc.getMessage());
			throw exc;
		}
		
		if (Pos.size() == 0) {

			ChangeEvent e = new ChangeEvent("Done");
			for (ChangeListener l : listeners)
				l.stateChanged(e);
			
			return null;
		}

		JLog.debug("Preparing Jigs...");		
		for (PO po : Pos)
			Jig.addPo(po);
		JLog.debug(Jig.getJigs().size() + " jig/s prepared");

		
		//
		// RAW IMAGE DOWNLOADS
		//
		JLog.debug("Downloading Images...");
		for (PO po : Pos)
			Downloader.addToQueue(po.getSku());
		
		// Wait for downloader to finish
		while (Downloader.isRunning()) {
			BThread.sleepSeconds(1);
		}

		for (Future<Object> f : Downloader.getFutures()) {
			
			try {
				f.get();
			} catch (ExecutionException ex1) {
				JLog.error("ExecutionException:");
				JLog.error(ex1.getCause().getMessage());
			} catch (InterruptedException ex2) {
				JLog.error(ex2.getMessage());
			}
		}
		Downloader.reset();
		JLog.debug("Downloads done");
		

		//
		// HIGHRES REPLICATION
		//
		JLog.debug("Replication started");
		for (Jig jig : Jig.getJigs()) {
			for (Sku sku : jig.getSkus())
				HighResReplicator.addToQueue(sku);
		}
		
		// Wait for replication to finish
		while (HighResReplicator.isRunning())
			BThread.sleepSeconds(1);
		
		for (Future<Object> f : HighResReplicator.getFutures()) {
			try {
				f.get();
			} catch (ExecutionException exc) {
				JLog.error("Execution Exception:");
				JLog.error(exc.getCause().getMessage());
			} catch (Exception exc) {
				JLog.error(exc.getMessage());
			}
		}
		HighResReplicator.reset();
		JLog.debug("Replication done");
		
		
		//
		// RENDERING / JIG PLOT
		//
		JLog.debug("Render started");
		for (Jig jig : Jig.getJigs())
			Renderer.addToQueue(jig);
		
		// Wait for render to finish
		while (Renderer.isRunning())
			BThread.sleepSeconds(1);
	
		for (Future<Object> f : Renderer.getFutures()) {
			
			try {
				f.get();
			} catch (ExecutionException ex1) {
				JLog.error("ExecutionException:");
				JLog.error(ex1.getCause().getMessage());
			} catch (InterruptedException ex2) {
				JLog.error(ex2.getMessage());
			}
		}
		Renderer.reset();
		JLog.debug("Render done");
		
		for (ChangeListener l : listeners)
			l.stateChanged(new ChangeEvent("Done"));
		
		return null;
	}
}
