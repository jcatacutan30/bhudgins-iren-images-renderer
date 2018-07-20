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

import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import iren.entities.RawSizes;
import iren.entities.ReplicationMeasure;
import iren.entities.Sku;


public class Downloader implements Callable<Object> {
	
	private static ConcurrentLinkedQueue<Sku> queue = new ConcurrentLinkedQueue<>();
	private static List<String> cache = new ArrayList<>();
	private static Map<String, Exception> errors = new HashMap<>();
	
	private static int runningThreads = 0;
	private static boolean isRunning = false;
	
	private static List<Future<Object>> futures = new ArrayList<>();
	private static BProgressMonitor bpm;
	
	private URL url;

	public static boolean isRunning() {
		return isRunning;
	}
	
	public static Map<String, Exception> getErrors() {
		return errors;
	}
	
	public static void reset() {
		queue = new ConcurrentLinkedQueue<>();
		cache = new ArrayList<>();
		futures = new ArrayList<>();
		runningThreads = 0;
		isRunning = false;
	}

	public static void stop() {
		
		queue = new ConcurrentLinkedQueue<>();
		for (Future<Object> ftr : getFutures())
			ftr.cancel(true);
		reset();
	}
	
	public static void addToQueue(Sku sku) {
		
		queue.add(sku);
		bpm.incrementTotalProgress();
		
		int maxThreads = Integer.parseInt(BProp.get("maxDownloadThreads"));

		if (!isRunning || runningThreads < maxThreads)
			runThreads();
	}
	
	private static void runThreads() {

		int maxThreads = Integer.parseInt(BProp.get("maxDownloadThreads"));
		
		for (; runningThreads < maxThreads; runningThreads++) {
			
			Downloader downloader = new Downloader();
			futures.add(BThread.addCompService(downloader));
		}
		
		isRunning = true;
	}
	
	public static List<Future<Object>> getFutures() {
		return futures;
	}
	
	@Override
	public Object call() throws Exception {
		
		while (true) {

			try {
			
				processDownload();
				bpm.incrementProgress();
			
			} catch (NoSuchElementException e) {
				
				break;
			}
			catch (Throwable e) {
				 
				checkIfDone();
				throw new Exception(e);
			}
		}
		
		checkIfDone();
		return null;
	}
	
	private void checkIfDone() {

		runningThreads--;
		if (queue.size() == 0 && runningThreads == 0)
			isRunning = false;
	}

	private void processDownload() throws Throwable {
		
		Sku sku = queue.remove();
		
		int retries = 5;
		while (true) {
			
			try {
				
				saveImage(sku);
				break;
			
			} catch (Exception e) {
				
				JLog.printStackTrace(e);
				retries--;
				
				if (retries == 0) {
					bpm.updateSubStatus("Unable to download " + sku.getSku());
					errors.put(sku.getSku(), e);
				}
				else
					BThread.sleepSeconds(2);
			}
		} // while not downloaded
		
	}
	
	/*
	private boolean fileExists(String path) throws MalformedURLException, SmbException {
	
		path = Helper.convertPathToSmb(path);
		
		try {
			
			SmbFile sfile = new SmbFile(path, Helper.getSmbAuthentication());
			
			if (sfile.exists() && sfile.isFile() && sfile.canRead())
				return true;
			return false;
			
		} catch (Exception e) {
			
			bpm.updateSubStatus("File existence check error: " + e.getMessage());
			return false;
		}
	}
	*/
	
	private void saveImage(Sku sku) throws Throwable {
		
		bpm.updateSubStatus(sku.getSku());
		
		String extension = ".jpg";
		if (sku.isFloating())
			extension = ".png";
		
		RawSizes rsz = ReplicationMeasure.get(sku).getRawSizes();
		
		// Use slashes since this will be used as a URL
		String imagePath1 = sku.getFamily() + "/" + sku.getDesign() + "/"
				+ rsz.getWidthCategory() + "-" + rsz.getDesignCategoryUpdated(sku) + extension;
		String imagePath2 = sku.getFamily() + "/" + sku.getDesign() + "/"
				+ rsz.getWidthCategory() + "-" + rsz.getDesignCategory(sku) + extension;
		
		sku.setRawImagePath(Paths.get(imagePath1));
		String path = BProp.get("imgPath") + imagePath1;
		
		url = new URL(path);
		HttpURLConnection huc =  (HttpURLConnection) url.openConnection();
		huc.setRequestMethod("HEAD");
		
		if (huc.getResponseCode() != HttpURLConnection.HTTP_OK) {

			sku.setRawImagePath(Paths.get(imagePath2));
			path = BProp.get("imgPath") + imagePath2;
			url = new URL(path);
			huc =  (HttpURLConnection) url.openConnection();

			if (huc.getResponseCode() != HttpURLConnection.HTTP_OK)
				throw new Exception("Unable to download " + sku.getSku() + " - " + path);
		}
		
		JLog.debug("cache check: " + sku.getRawImagePath());
		if (cache.contains(sku.getRawImagePath().toString()) && sku.getRawImagePath().toFile().exists())
			return;
		cache.add(sku.getRawImagePath().toString());
		
		Path dstPath = Paths.get(FilenameUtils.getFullPath(
				BProp.get("downloadDir")), sku.getRawImagePath().toString());
		
		if (!dstPath.toFile().exists())
			Files.createDirectories(dstPath);
		
		FloorManager.addToQueue(Paths.get(FilenameUtils.getFullPath(BProp.get("downloadDir")), sku.getFamily()));

		InputStream in = url.openStream();
		try {
			Files.copy(in, dstPath, StandardCopyOption.REPLACE_EXISTING);
		} catch (Exception e) {
			in.close();
			throw e;
		}
	    in.close();
	}
	
	/*
	private void _saveImage(Sku sku) throws Exception {
		
		bpm.updateSubStatus(sku.getSku());
		
		String extension = ".jpg";
		if (sku.isFloating())
			extension = ".png";
		
		RawSizes rsz = ReplicationMeasure.get(sku).getRawSizes();
		
		String imagePath1 = sku.getFamily() + File.separator + sku.getDesign() + File.separator
			+ rsz.getWidthCategory() + "-" + rsz.getDesignCategoryUpdated(sku) + extension;
		String imagePath2 = sku.getFamily() + File.separator + sku.getDesign() + File.separator
				+ rsz.getWidthCategory() + "-" + rsz.getDesignCategory(sku) + extension;
		
		
		String path = "192.168.20.184" + File.separator + "Images"
			+ File.separator + "RawImages" + File.separator + imagePath1;
		sku.setRawImagePath(Paths.get(imagePath1));

		if (!fileExists(path)) {
			path = "192.168.20.184" + File.separator + "Images"
				+ File.separator + "RawImages" + File.separator + imagePath2;
			sku.setRawImagePath(Paths.get(imagePath2));
			
			if (!fileExists(path)) {
				path = "192.168.20.184" + File.separator + "Images2"
					+ File.separator + "RawImages" + File.separator + imagePath1;
				sku.setRawImagePath(Paths.get(imagePath1));

				if (!fileExists(path)) {
					path = "192.168.20.184" + File.separator + "Images2"
						+ File.separator + "RawImages" + File.separator + imagePath2;
					sku.setRawImagePath(Paths.get(imagePath2));
				}
			}
		}
		
		if (!fileExists(path))
			throw new Exception("File does not exist. " + sku.getSku() + " - " + path);
		
		
		File dest = new File(BPath.fixSeparator(BProp.get("downloadDir")) + sku.getRawImagePath());
		
		if (cache.contains(path) || (dest.exists() && dest.isFile() && dest.canRead()))
			return;
		
		Path dstPath = Paths.get(FilenameUtils.getFullPath(dest.getPath()));
		Files.createDirectories(dstPath);
		
		SmbFile sourceSmb = new SmbFile(
			Helper.convertPathToSmb(path),
			Helper.getSmbAuthentication()
		);
		
		// Copy File
		InputStream is = null;
	    OutputStream os = null;
	    
	    try {

	        os = new FileOutputStream(dest);
			is = sourceSmb.getInputStream();
	        
	        byte[] buffer = new byte[1024 * 1024 * 1024];
	        int length;
	        while ((length = is.read(buffer)) > 0) {
	            os.write(buffer, 0, length);
	        }
	        
	        is.close();
	        os.close();
	        
	    } catch (Exception e) {

	        is.close();
	        os.close();
    		throw new Exception("File copy error: " + e.getMessage());
	    }

	}
	*/

	public static void setProgressMonitor(BProgressMonitor b) {
		bpm = b;
	}

}
