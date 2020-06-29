package iren.logic;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Future;

import org.apache.commons.io.FilenameUtils;

import JLog2.JLog;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Sku;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import iren.entities.CustomCase;
import iren.entities.PO;
import iren.entities.Product;
import iren.entities.RawSizes;
import iren.entities.ReplicationMeasure;


public class Downloader implements Callable<Object> {
	
	private static ConcurrentLinkedQueue<PO> queue = new ConcurrentLinkedQueue<>();
	private static List<String> cache = new ArrayList<>();
	private static Map<String, Exception> errors = new HashMap<>();
	
	private static int runningThreads = 0;
	private static boolean isRunning = false;
	
	private static List<Future<Object>> futures = new ArrayList<>();
	private static BProgressMonitor bpm;
	
	private URL url;

//	public static boolean isRunning() {
//		JLog.debug("Running threads: " + runningThreads + ", Queue size: " + queue.size());
//		return isRunning;
//	}
//	
//	public static Map<String, Exception> getErrors() {
//		return errors;
//	}
//	
//	public static void reset() {
//		queue = new ConcurrentLinkedQueue<>();
//		cache = new ArrayList<>();
//		futures = new ArrayList<>();
//		runningThreads = 0;
//		isRunning = false;
//	}
//
//	public static void stop() {
//		
//		queue = new ConcurrentLinkedQueue<>();
//		for (Future<Object> ftr : getFutures())
//			ftr.cancel(true);
//		reset();
//	}
//	
//	public static void addToQueue(PO po) {
//		
//		queue.add(po);
//		bpm.incrementTotalProgress();
//		
//		JLog.debug("- - - - - - ADDED TO QUEUE: " + po.getSku().getSku());
//		
//		int maxThreads = Integer.parseInt(BProp.get("maxDownloadThreads"));
//
//		if (!isRunning || runningThreads < maxThreads)
//			runThreads();
//	}
//	
//	private static void runThreads() {
//
//		int maxThreads = Integer.parseInt(BProp.get("maxDownloadThreads"));
//		
//		for (; runningThreads < maxThreads; runningThreads++) {
//			
//			Downloader downloader = new Downloader();
//			futures.add(BThread.addCompService(downloader));
//		}
//		
//		isRunning = true;
//	}
//	
//	public static List<Future<Object>> getFutures() {
//		return futures;
//	}
	
	@Override
	public Object call() throws Exception {
		
		while (true) {

			try {
			
//				processDownload();
				JLog.debug("- - - - - - PROCESS DOWNLOAD EXITED");
				bpm.incrementProgress();
			
			} catch (NoSuchElementException e) {
				
				break;
			}
			catch (Throwable e) {
				 
//				checkIfDone();
				throw new Exception(e);
			}
		}

//		checkIfDone();
		return null;
	}
	
//	private void checkIfDone() {
//
//		runningThreads--;
//		if (queue.size() == 0 && runningThreads == 0)
//			isRunning = false;
//	}
//
//	private void processDownload() throws Throwable {
//		
//		PO po = queue.remove();
//		
//		JLog.debug("- - - - - - DOWNLOADING: " + po.getSku().getSku());
//		
//		int retries = 5;
//		while (true) {
//			
//			try {
//				
//				saveImage(po);
//				JLog.debug("- - - - - - DOWNLOADED: " + po.getSku().getSku());
//				break;
//			
//			} catch (Exception e) {
//				
//				JLog.printStackTrace(e);
//				retries--;
//				
//				if (retries == 0) {
//					bpm.updateSubStatus("Unable to download " + po.getSku().getSku());
//					errors.put(po.getSku().getSku(), e);
//				}
//				else {
//					bpm.updateSubStatus("Retrying download " + po.getSku().getSku());
//					BThread.sleepSeconds(2);
//				}
//			}
//		} // while not downloaded
//		
//	}
//	
//	private void saveImage(PO po) throws Throwable {
//		
//		Sku sku = po.getSku();
//		bpm.updateSubStatus(sku.getSku());
//		
//		String extension = ".jpg";
//		if (sku.isFloating())
//			extension = ".png";
//		
//		RawSizes rsz = null;
//		String imagePath1 = null;
//		String imagePath2 = null;
//		
//	
//		if (sku.getProduct().equals(Product.LEATHER_WALLET)) {
//			
//			imagePath1 = sku.getFamily() + "/" + sku.getDesign() + "/"
//					+ sku.getProduct() + "-" + sku.getColor() + "-"
//					+ sku.getDevice() + extension;
//			imagePath2 = imagePath1;
//		}
//		else {
//			
//			rsz = ReplicationMeasure.get(sku).getRawSizes();
//			imagePath1 = sku.getFamily() + "/" + sku.getDesign() + "/"
//					+ rsz.getWidthCategory() + "-" + rsz.getDesignCategoryUpdated(sku) + extension;
//			imagePath2 = sku.getFamily() + "/" + sku.getDesign() + "/"
//					+ rsz.getWidthCategory() + "-" + rsz.getDesignCategory(sku) + extension;
//		}
//		
//		
//		sku.setRawImagePath(Paths.get(imagePath1));
//		String basePath = BProp.get("imgPath");
//		
//		if (sku.isCustomCase()) {
//			basePath = BProp.get("ccaseImgPath");
//			
//			imagePath1 = CustomCase.getImagePath(po.getSrn());
//			if (imagePath1.startsWith("http"))
//				basePath = "";
//			
//			imagePath2 = imagePath1;
//		}
//		
//
//		String path = basePath + imagePath1;
//		JLog.debug(path);
//		url = new URL(path);
//		HttpURLConnection huc =  (HttpURLConnection) url.openConnection();
//		huc.setRequestMethod("HEAD");
//		
//		if (huc.getResponseCode() != HttpURLConnection.HTTP_OK) {
//
//			sku.setRawImagePath(Paths.get(imagePath2));
//			path = basePath + imagePath2;
//			url = new URL(path);
//			huc =  (HttpURLConnection) url.openConnection();
//
//			if (huc.getResponseCode() != HttpURLConnection.HTTP_OK)
//				throw new Exception("Unable to download " + sku.getSku() + " - " + path);
//		}
//		
//		if (cache.contains(sku.getRawImagePath().toString()) && sku.getRawImagePath().toFile().exists())
//			return;
//		cache.add(sku.getRawImagePath().toString());
//		
//		Path dstPath = Paths.get(FilenameUtils.getFullPath(
//				BProp.get("downloadDir")), sku.getRawImagePath().toString());
//		
//		if (!dstPath.toFile().exists())
//			Files.createDirectories(dstPath);
//		
//		FloorManager.addToQueue(Paths.get(FilenameUtils.getFullPath(BProp.get("downloadDir")), sku.getFamily()));
//
//		InputStream in = null;
//		
//		try {
//			in = url.openStream();
//			Files.copy(in, dstPath, StandardCopyOption.REPLACE_EXISTING);
//		} catch (Exception e) {
//			in.close();
//			throw new Exception("Unable to download " + url.getPath(), e);
//		}
//		if (in != null)
//			in.close();
//	}
//
//
//	public static void setProgressMonitor(BProgressMonitor b) {
//		bpm = b;
//	}

}