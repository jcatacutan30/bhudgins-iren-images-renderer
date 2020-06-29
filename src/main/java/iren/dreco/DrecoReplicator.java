package iren.dreco;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import JLog2.JLog;
import dreco.SavePaths;
import dreco.model.ImageType;
import dreco.replication.Replicator;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Sku;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.IBProgressMonitor;
import iren.entities.PO;
import iren.logic.FloorManager;

public class DrecoReplicator {
	
	private static BProgressMonitor bpmonitor;
	
	public static void setBPM(BProgressMonitor b) {
		bpmonitor = b;
	}
	
	private static void status(String stats) {
		if (bpmonitor == null)
			return;
		bpmonitor.updateSubStatus(stats);
	}

	public static void replicate(PO po) {
		
		Sku sku = po.getSku();
		
		status("Dreco2 Replicating - " + po.getSku().getSku());

		List<String> fam = new ArrayList<>();
		fam.add(sku.getFamily() + Sku.SEPARATOR + sku.getDesign());
		
		List<String> dev = new ArrayList<>();
		dev.add("H" + sku.getProduct() + sku.getColor() + "-" + sku.getDevice());
		
		ArrayList<String> img = new ArrayList<>();
		img.add(ImageType.HIGH_RES);
		
		String ext = (sku.isFloating() ? "png" : "jpg");
		Path highresPath = Paths.get(BProp.get("downloadDir"), sku.getSku() + "." + ext);
		
		SavePaths savePaths = new SavePaths();
		savePaths.set(SavePaths.HIGH_RES, highresPath.toAbsolutePath().toString());
		
		BProgressMonitor bpm = new BProgressMonitor();
		bpm.addListener(new IBProgressMonitor() {

			@Override
			public void progressed(int pro, int totPro) {}

			@Override
			public void done() {

				FloorManager.addToQueue(highresPath);
			}
		});
		
		try {
			
			Replicator.replicate(fam, dev, img, bpm, savePaths);
			
			while (bpm.getProgress() != bpm.getTotalProgress())
				TimeUnit.SECONDS.sleep(1);
			
			po.getSku().setRawImagePath(highresPath);
		
		}
		catch (Exception exc) { JLog.printStackTrace(exc); }
	}
}
