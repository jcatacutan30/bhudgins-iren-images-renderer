package iren.logic;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.io.FilenameUtils;

import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;
import hudgins.bobby.data.BProp;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.KillSwitch;
import iren.entities.CustomCase;
import iren.entities.DownloadItem;
import iren.entities.Product;
import iren.entities.RawSizes;
import iren.entities.ReplicationMeasure;

public class DownloadWorker extends AbstractWorker<DownloadItem> {
	
	public static List<String> cache = new ArrayList<>();
	private BProgressMonitor bpm;

	public DownloadWorker(AbstractFacilitator<DownloadItem> facilitator,
			BProgressMonitor bpm) {
		super(facilitator);
		this.bpm = bpm;
	}

	@Override
	protected void process(DownloadItem item) throws Exception {

		if (KillSwitch.isOn())
			return;
		
		bpm.updateSubStatus("Downloading " + item.getSku() + " image");
		
		String extension = ".jpg";
		if (item.getSku().isFloating())
			extension = ".png";
		
		RawSizes rsz = null;
		String imagePath1 = null;
		String imagePath2 = null;
		
	
		if (item.getSku().getProduct().equals(Product.LEATHER_WALLET)) {
			
			imagePath1 = item.getSku().getFamily() + "/" + item.getSku().getDesign() + "/"
					+ item.getSku().getProduct() + "-" + item.getSku().getColor() + "-"
					+ item.getSku().getDevice() + extension;
			imagePath2 = imagePath1;
		}
		else {
			
			rsz = ReplicationMeasure.get(item.getSku()).getRawSizes();
			imagePath1 = item.getSku().getFamily() + "/" + item.getSku().getDesign() + "/"
					+ rsz.getWidthCategory() + "-" + rsz.getDesignCategoryUpdated(item.getSku()) + extension;
			imagePath2 = item.getSku().getFamily() + "/" + item.getSku().getDesign() + "/"
					+ rsz.getWidthCategory() + "-" + rsz.getDesignCategory(item.getSku()) + extension;
		}
		
		
		String basePath = BProp.get("imgPath");
		String altBasePath = BProp.get("imgPath");
		
		if (item.getSku().isCustomCase()) {
			
			basePath = BProp.get("ccaseImgPath");
			altBasePath = BProp.get("alternateCcaseImgPath");
			
			imagePath1 = CustomCase.getImagePath(item.getSrn());
			if (imagePath1.startsWith("http"))
				basePath = "";

			imagePath2 = imagePath1;
			if (!imagePath1.startsWith("http"))
				imagePath2 = altBasePath + imagePath1;
		}
		
		item.getSku().setRawImagePath(Paths.get(imagePath1));
		

		String path = basePath + imagePath1;
		JLog.debug("Checking: " + path);
		
		URL url = new URL(path);
		HttpURLConnection huc =  (HttpURLConnection) url.openConnection();
		huc.setRequestMethod("HEAD");
		
		if (huc.getResponseCode() != HttpURLConnection.HTTP_OK) {

			item.getSku().setRawImagePath(Paths.get(imagePath2));
			path = basePath + imagePath2;
			JLog.debug("Checking: " + path);
			
			url = new URL(path);
			huc =  (HttpURLConnection) url.openConnection();

			if (huc.getResponseCode() != HttpURLConnection.HTTP_OK)
				throw new Exception("Unable to find image " + item.getSku().getSku() + " - " + path);
		}
		
		if (cache.contains(item.getSku().getRawImagePath().toString())
				&& item.getSku().getRawImagePath().toFile().exists())
			return;
		
		cache.add(item.getSku().getRawImagePath().toString());
		
		Path dstPath = Paths.get(FilenameUtils.getFullPath(
				BProp.get("downloadDir")), item.getSku().getRawImagePath().toString());
		
		if (!dstPath.toFile().exists())
			Files.createDirectories(dstPath);
		
		if (!item.getSku().isCustomCase()) {
			FloorManager.addToQueue(Paths.get(FilenameUtils.getFullPath(BProp.get("downloadDir")),
					item.getSku().getFamily()));
		}
		else {
			FloorManager.addToQueue(Paths.get(FilenameUtils.getFullPath(
					BProp.get("downloadDir")), item.getSku().getRawImagePath().getParent().toString()));
		}

		InputStream in = null;
		
		try {
			in = url.openStream();
			Files.copy(in, dstPath, StandardCopyOption.REPLACE_EXISTING);
		} catch (Exception e) {
			in.close();
			throw new Exception("Unable to download " + url.getPath(), e);
		}
		if (in != null)
			in.close();
	}
	
	@Override
	protected void processBatch(Collection<DownloadItem> item) throws Exception {
		for (DownloadItem di : item) process(di);
	}
}
