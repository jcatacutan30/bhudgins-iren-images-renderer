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
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.data.Sku;
import iren.entities.PO;
import iren.entities.Product;
import iren.entities.ReplicationMeasure;

import JLog2.JLog;

public class HighResReplicator implements Callable<Object> {

	protected PO po;
	protected Sku Sku;
	protected int Picker;
	
	protected static ConcurrentLinkedQueue<HighResReplicator> replicators = new ConcurrentLinkedQueue<>();
	protected static int running = 0;
	protected static boolean isRunning = false;
	
	protected static List<Future<Object>> futures = new ArrayList<>();
	protected static Map<String, Exception> errors = new HashMap<>();
	
	protected static BProgressMonitor bpm;
	
	public static void addToQueue(PO po, int picker) {
		
		replicators.add(new HighResReplicator(po, picker));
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
	
	public HighResReplicator(PO po, int picker) {
		this.po = po;
		Sku = po.getSku();
		Picker = picker;
	}

	@Override
	public Object call() throws Exception {

		try {

			bpm.updateSubStatus(Sku.getSku());
			
			if (Sku.getProduct().equals(Product.LEATHER_WALLET)
					|| Sku.getProduct().equals(Product.PASSPORT_HOLDER))
				LeatherReplicator.replicate(po, Picker);
			else
				replicate();
			
		} catch (Exception exc) {

			bpm.updateSubStatus(Sku.getSku() + " - Replication Error: " + exc.getMessage());
			JLog.printStackTrace(exc);
			errors.put(Sku.getSku(), exc);
		}

		bpm.incrementProgress();
		running--;
		checkIfAllDone();
		return null;
	}
	
	protected void replicate() throws Exception {
		
		String imagePath = BPath.fixSeparator(BProp.get("downloadDir")) + Sku.getRawImagePath().toString();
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
			errors.put(Sku.getSku(), exc);
			throw exc;
		}
		
		ReplicationMeasure rm = ReplicationMeasure.get(Sku);
		Dimension imageSize = new Dimension(
			rm.getSize().width - rm.getInsets().left - rm.getInsets().right,
			rm.getSize().height - rm.getInsets().top - rm.getInsets().bottom
		);
			
		String extension = "jpg";
		if (Sku.isFloating())
			extension = "png";
		
		String path = BProp.get("replicationDir").replace("/", File.separator) + Sku.getSku() + "." + extension;
		if (Sku.isCustomCase())
			path = BProp.get("replicationDir").replace("/", File.separator) + Sku.getSku() + "-" + po.getSrn() + extension;
		
		Sku.setReplicatedImagePath(Paths.get(path));

		boolean isTopCrop = false;
		if (rm.getInsets().top > rm.getInsets().bottom) {
			int insetDiff = rm.getInsets().top - rm.getInsets().bottom;
			if (insetDiff < 0)
				insetDiff = insetDiff * -1;
			if (insetDiff > 50)
				isTopCrop = true;
		}

		BufferedImage image = BImage.fillSizeAndCrop(img, imageSize,
			Sku.isFloating(), isTopCrop);
		
			
			// Attach Head Case logo if applicable
			if (Sku.hasLogo() && !Sku.isCustomCase()) {
				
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
	
					if (Sku.getLogoForegroundColor() != null)
						logoImg = BImage.colorOverlay(logoImg, Sku.getLogoForegroundColor(), true);
	
					if (Sku.getLogoBackgroundColor() != null || Sku.isFloating()) {
	
						Composite cmp = g.getComposite();
						
						if (Sku.isFloating()) {
							g.setComposite(AlphaComposite.Clear);
							g.setColor(Color.RED);
						}
						else {
							g.setColor(Sku.getLogoBackgroundColor());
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

		BImage.saveImage(image, extension, path, Sku.isFloating(), 1f);
		FloorManager.addToQueue(Paths.get(path));
	}

	public static void setProgressMonitor(BProgressMonitor b) {
		bpm = b;
	}

	public static Map<String, Exception> getErrors() {
		return errors;
	}
}
