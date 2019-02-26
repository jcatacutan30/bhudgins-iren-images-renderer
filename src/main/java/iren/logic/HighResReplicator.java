package iren.logic;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Graphics2D;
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
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import iren.entities.Sku;
import iren.entities.Product;
import iren.entities.ReplicationMeasure;

public class HighResReplicator implements Callable<Object> {

	protected Sku sku;
	protected String poLocation;
	
	protected static ConcurrentLinkedQueue<HighResReplicator> replicators = new ConcurrentLinkedQueue<>();
	protected static int running = 0;
	protected static boolean isRunning = false;
	
	protected static List<Future<Object>> futures = new ArrayList<>();
	protected static Map<String, Exception> errors = new HashMap<>();
	
	protected static BProgressMonitor bpm;
	
	public static void addToQueue(Sku sku, String poLoc) {
		
		replicators.add(new HighResReplicator(sku, poLoc));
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
	
	protected static void run() {
		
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

	protected static void checkIfAllDone() {
		
		if (running == 0 && replicators.size() == 0) {
			
			isRunning = false;
		}
	}
	
	public HighResReplicator(Sku s, String poLoc) {
		sku = s;
		poLocation = poLoc;
	}

	@Override
	public Object call() throws Exception {

		try {

			bpm.updateSubStatus(sku.getSku());
			
			if (sku.getProduct().equals(Product.LEATHER_WALLET))
				LeatherReplicator.replicate(sku, poLocation);
			else
				replicate();
			
		} catch (Exception exc) {

			bpm.updateSubStatus(sku.getSku() + " - Replication Error: " + exc.getMessage());
			JLog.printStackTrace(exc);
			errors.put(sku.getSku(), exc);
		}

		bpm.incrementProgress();
		running--;
		checkIfAllDone();
		return null;
	}
	
	protected void replicate() throws Exception {
		
		String imagePath = BPath.fixSeparator(BProp.get("downloadDir")) + sku.getRawImagePath().toString();
		BufferedImage img = null;
		
		try {
			img = ImageIO.read(new File(imagePath));
		} catch (Exception exc) {
			JLog.error("Unable to read file: " + imagePath);
			throw new Exception("Unable to read file: " + imagePath, exc);
		}
		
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

		BufferedImage image = BImage.fillSizeAndCrop(img, imageSize, sku.isFloating());
		
			
			// Attach Head Case logo if applicable
			if (sku.hasLogo() && !sku.isCustomCase()) {
				
				try {
				
					BufferedImage tmpImg = new BufferedImage(image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB);
					tmpImg.getGraphics().drawImage(image, 0, 0, null);
					image = tmpImg;
					
					Graphics2D g = (Graphics2D) image.getGraphics();
					
					String logoPath = "/hc-logo-1.png";
					if (rm.getLogoSize() == 2)
						logoPath = "/hc-logo-2.png";
					else if (rm.getLogoSize() == 3)
						logoPath = "/hc-logo-3.png";
					
					BufferedImage logoImg = ImageIO.read(getClass().getResourceAsStream(logoPath));
					Point logoPosn = rm.getLogoPosition();
					int logoYPos = image.getHeight(null) - logoImg.getHeight(null) - logoPosn.y;
					int logoXPos = logoPosn.x;
	
					if (sku.getLogoForegroundColor() != null)
						logoImg = BImage.colorOverlay(logoImg, sku.getLogoForegroundColor(), true);
	
					if (sku.getLogoBackgroundColor() != null || sku.isFloating()) {
	
						Composite cmp = g.getComposite();
						
						if (sku.isFloating()) {
							g.setComposite(AlphaComposite.Clear);
							g.setColor(Color.RED);
						}
						else {
							g.setColor(sku.getLogoBackgroundColor());
						}
						
						g.fillRect(logoXPos, logoYPos, logoImg.getWidth(null), logoImg.getHeight(null));
						g.setComposite(cmp);
					}
					
					g.drawImage(logoImg, logoXPos, logoYPos, null);
					g.dispose();
				
				} catch (Exception e) {
					
					bpm.updateSubStatus("Head Case logo error: " + e.getMessage());
					throw e;
				}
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
