package iren.logic;

import java.awt.AlphaComposite;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Future;

import javax.imageio.ImageIO;

import hudgins.bobby.data.BPath;
import hudgins.bobby.data.BProp;
import hudgins.bobby.imaging.BImage;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import iren.entities.Sku;
import iren.entities.ReplicationMeasure;

public class HighResReplicator implements Callable<Object> {

	private Sku sku;
	
	private static ConcurrentLinkedQueue<HighResReplicator> replicators = new ConcurrentLinkedQueue<>();
	private static int running = 0;
	private static boolean isRunning = false;
	
	private static List<Future<Object>> futures = new ArrayList<>();
	private static Map<String, Exception> errors = new HashMap<>();
	
	private static BProgressMonitor bpm;
	
	public static void addToQueue(Sku sku) {
		
		replicators.add(new HighResReplicator(sku));
		bpm.incrementTotalProgress();
		
		if (!isRunning)
			run();
	}
	
	public static void reset() {
		
		replicators = new ConcurrentLinkedQueue<>();
		futures = new ArrayList<>();
		running = 0;
		isRunning = false;
	}

	public static void stop() {
		
		replicators = new ConcurrentLinkedQueue<>();
		for (Future<Object> ftr : getFutures())
			ftr.cancel(true);
		reset();
	}
	
	public static List<Future<Object>> getFutures() {
		return futures;
	}
	
	private static void run() {
		
		isRunning = true;
		
		BThread.addCompService(
			new Callable<Object>() {
				@Override
				public Object call() throws Exception {
					
					int retries = 0;
					int maxRetries = 2;
					
					while (true) {
						
						if (running < Integer.parseInt(BProp.get("maxRenderers"))) {
							
							try {
								
								HighResReplicator r = replicators.remove();
								Future<Object> f = BThread.addCompService(r);
								futures.add(f);
								running++;
								
							} catch (NoSuchElementException e) {
								
								retries++;
								if (retries == maxRetries)
									break;

								BThread.sleepSeconds(2);
							}
						}
						else
							BThread.sleepSeconds(1);
					}
					
					return null;
				}
			}
		);
	}
	
	public static boolean isRunning() {
		return isRunning;
	}

	private static void checkIfAllDone() {
		
		if (running == 0 && replicators.size() == 0) {
			
			isRunning = false;
		}
	}
	
	public HighResReplicator(Sku s) {
		sku = s;
	}

	@Override
	public Object call() throws Exception {

		try {
			
			replicate();
			
		} catch (Exception exc) {
			
			errors.put(sku.getSku(), exc);
		}

		bpm.incrementProgress();
		running--;
		checkIfAllDone();
		return null;
	}
	
	private void replicate() throws Exception {
		
		bpm.updateSubStatus(sku.getSku());
		String imagePath = BPath.fixSeparator(BProp.get("downloadDir")) + sku.getRawImagePath().toString();
		BufferedImage img = ImageIO.read(new File(imagePath));
		// BufferedImage img = BImage.load(Paths.get(imagePath));
		
		if (img == null) {
			bpm.updateSubStatus("Unable to load image: " + imagePath);
			Exception exc = new Exception("Unable to load " + imagePath);
			errors.put(sku.getSku(), exc);
			throw exc;
		}
		
		ReplicationMeasure rm = ReplicationMeasure.get(sku);
		Dimension imageSize = new Dimension(
			rm.getSize().width - rm.getInsets().left - rm.getInsets().right,
			rm.getSize().height - rm.getInsets().top - rm.getInsets().bottom
		);
			
		String extension = "jpg";
		if (sku.isFloating())
			extension = "png";
		
		String path = BProp.get("replicationDir").replace("/", File.separator) + sku.getSku() + "." + extension;
		sku.setReplicatedImagePath(Paths.get(path));

		Image image = BImage.fillSizeAndCrop(img, imageSize, sku.isFloating());
		
		try {
			
			// Attach Head Case logo if applicable
			if (sku.hasLogo()) {
				
				Graphics2D g = (Graphics2D) image.getGraphics();
				
				String logoPath = "/hc-logo-1.png";
				if (rm.getLogoSize() == 2)
					logoPath = "/hc-logo-2.png";
				else if (rm.getLogoSize() == 3)
					logoPath = "/hc-logo-3.png";
				
				Image logoImg = ImageIO.read(getClass().getResourceAsStream(logoPath));
				Point logoPosn = rm.getLogoPosition();
				int logoYPos = image.getHeight(null) - logoImg.getHeight(null) - logoPosn.y;
				int logoXPos = logoPosn.x;

				if (sku.getLogoForegroundColor() != null)
					logoImg = BImage.colorOverlay(logoImg, sku.getLogoForegroundColor(), sku.isFloating());
				
				if (sku.getLogoBackgroundColor() != null || sku.isFloating()) {
					
					if (sku.isFloating())
						g.setComposite(AlphaComposite.Clear);
					
					g.setColor(sku.getLogoBackgroundColor());
					g.fillRect(logoXPos, logoYPos, logoImg.getWidth(null), logoImg.getHeight(null));
					
					g.setComposite(AlphaComposite.SrcOver);
				}
				
				g.drawImage(logoImg, logoXPos, logoYPos, null);
				g.dispose();
			}
			
		} catch (Exception e) {
			
			bpm.updateSubStatus("Head Case logo error: " + e.getMessage());
			throw e;
		}

		BImage.saveImage(image, extension, path, sku.isFloating());
		FloorManager.addToQueue(Paths.get(path));
	}

	public static void setProgressMonitor(BProgressMonitor b) {
		bpm = b;
	}

	public static Map<String, Exception> getErrors() {
		return errors;
	}
}
