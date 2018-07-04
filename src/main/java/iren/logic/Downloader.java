package iren.logic;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Future;

import org.apache.commons.io.FilenameUtils;

import hudgins.bobby.data.BPath;
import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import iren.Helper;
import iren.entities.Sku;
import jcifs.smb.SmbException;
import jcifs.smb.SmbFile;


public class Downloader implements Callable<Object> {
	
	private static ConcurrentLinkedQueue<Sku> queue = new ConcurrentLinkedQueue<>();
	private static ConcurrentMap<Sku, String> errors = new ConcurrentHashMap<>();
	private static List<String> cache = new ArrayList<>();
	
	private static int runningThreads = 0;
	private static boolean isRunning = false;
	
	private static List<Future<Object>> futures = new ArrayList<>();

	public static boolean isRunning() {
		return isRunning;
	}
	
	public static void reset() {
		queue = new ConcurrentLinkedQueue<>();
		errors = new ConcurrentHashMap<>();
		cache = new ArrayList<>();
		futures = new ArrayList<>();
		runningThreads = 0;
		isRunning = false;
	}
	
	public static void addToQueue(Sku sku) {
		
		queue.add(sku);
		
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
			
			} catch (NoSuchElementException e) {
				
				break;
			}
		}
		
		runningThreads--;
		if (queue.size() == 0 && runningThreads == 0)
			isRunning = false;
		
		return null;
	}

	private void processDownload() {
		
		Sku sku = queue.remove();
		
		try {
			saveImage(sku);
			
		} catch (Exception e) {
				
			JLog.error("Image Download Error: " + e.getMessage());
			errors.put(sku, e.getMessage());
		}
	}
	
	private boolean fileExists(String path) throws MalformedURLException, SmbException {
	
		path = Helper.convertPathToSmb(path);
		
		try {
			
			SmbFile sfile = new SmbFile(path, Helper.getSmbAuthentication());
			
			if (sfile.exists() && sfile.isFile() && sfile.canRead())
				return true;
			return false;
			
		} catch (Exception e) {
			
			JLog.error("File existence check error: " + e.getMessage());
			return false;
		}
	}
	
	private void saveImage(Sku sku) throws IOException {
		
		JLog.debug("Downloading " + sku.getSku());
		
		String extension = ".jpg";
		if (sku.isFloating())
			extension = ".png";
		
		String imagePath1 = sku.getFamily() + File.separator + sku.getDesign() + File.separator
			+ sku.getWidthCategory() + "-" + sku.getDesignCategoryUpdated() + extension;
		String imagePath2 = sku.getFamily() + File.separator + sku.getDesign() + File.separator
				+ sku.getWidthCategory() + "-" + sku.getDesignCategory() + extension;
		
		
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
		
		if (!fileExists(path)) {
			JLog.error("File does not exist");
			JLog.error(sku.getSku());
			JLog.error(path);
			return;
		}
		
		try {
			BPath.fixSeparator(BProp.get("downloadDir"));
		} catch (Exception exc) {
			JLog.error("BPath Error: " + exc.getMessage());
			exc.printStackTrace();
			throw exc;
		}
		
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
	        
	        byte[] buffer = new byte[1024 * 1024];
	        int length;
	        while ((length = is.read(buffer)) > 0) {
	            os.write(buffer, 0, length);
	        }
	        
	    }
	    catch (Exception e) {
	    	
    		JLog.error("File copy error: " + e.getMessage());
	    		
	    } finally {
	    
	    	
	        is.close();
	        os.close();
	    }

	}

}
