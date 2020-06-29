package iren.logic;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;

import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;
import QueueProcess.ICallback;
import hudgins.bobby.data.BProp;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.KillSwitch;
import iren.entities.DownloadItem;

public class DownloadFacilitator extends AbstractFacilitator<DownloadItem> {
	
	private Map<String, Throwable> downloadErrors = new HashMap<>();
	BProgressMonitor bpm;

	public DownloadFacilitator(ExecutorService executor, ICallback icb, BProgressMonitor bpm) {
		super(executor, icb, null);
		setMaxThreads(BProp.getInt("maxDownloadThreads"));
		this.bpm = bpm;
	}
	
	@Override
	public void addToQueue(DownloadItem item) {
		bpm.incrementTotalProgress();
		super.addToQueue(item);
	}

	@Override
	protected AbstractWorker<DownloadItem> createQueueWorker() {
		return new DownloadWorker(this, bpm);
	}

	@Override
	protected String getFacilitatorName() {
		return "DownloadFacilitator";
	}

	@Override
	protected void itemsDone(Collection<DownloadItem> items) {

		if (KillSwitch.isOn())
			stop();
		
		bpm.incrementProgress(items.size());
		super.itemsDone(items);
	}
	
	public void stop() {
		this.queue.clear();
	}
	
	protected void itemsError(Collection<DownloadItem> items, Throwable err) {

		if (KillSwitch.isOn())
			stop();
		
		int maxDownloadRetries = BProp.getInt("maxDownloadRetries");
		
		for (DownloadItem item : items) {
			
			if (item.getRetries() >= maxDownloadRetries) {
				downloadErrors.put(item.getSku().getSku(), err);
				bpm.incrementProgress(items.size());
				super.itemsError(items, err);
				return;
			}
		}
		
		for (DownloadItem item : items) {
			
			JLog.debug("Retrying download: " + item.getSku().getSku()
					+ " (" + item.getRetries() + ")");
			item.incrementRetries();
			BThread.sleepSeconds(1);
			addToQueue(item);
		}
	}
	
	public Map<String, Throwable> getDownloadErrors() {
		return downloadErrors;
	}

}
