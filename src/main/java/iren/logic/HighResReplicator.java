package iren.logic;

import java.awt.AlphaComposite;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Future;

import javax.imageio.ImageIO;

import hudgins.bobby.data.BPath;
import hudgins.bobby.data.BProp;
import hudgins.bobby.imaging.BImage;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import iren.entities.Sku;
import iren.entities.UnitMeasurement;

public class HighResReplicator implements Callable<Object> {

	private Sku sku;
	
	private static ConcurrentLinkedQueue<HighResReplicator> replicators = new ConcurrentLinkedQueue<>();
	private static int running = 0;
	private static boolean isRunning = false;
	
	private static List<Future<Object>> futures = new ArrayList<>();
	
	public static void addToQueue(Sku sku) {
		
		replicators.add(new HighResReplicator(sku));
		
		if (!isRunning)
			run();
	}
	
	public static void reset() {
		
		replicators = new ConcurrentLinkedQueue<>();
		futures = new ArrayList<>();
		running = 0;
		isRunning = false;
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
		
		JLog.debug("Replicating " + sku.getSku());
		String imagePath = BPath.fixSeparator(BProp.get("downloadDir")) + sku.getRawImagePath().toString();
		BufferedImage img = ImageIO.read(new File(imagePath));
		
		if (img == null) {
			JLog.error("Unable to load image: " + imagePath);
		}
		
		UnitMeasurement um = sku.getUnitMeasurement();
		Dimension imageSize = new Dimension(
			um.getSize().width - um.getInsets().left - um.getInsets().right,
			um.getSize().height - um.getInsets().top - um.getInsets().bottom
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
				if (um.getLogoSize() == 2)
					logoPath = "/hc-logo-2.png";
				else if (um.getLogoSize() == 3)
					logoPath = "/hc-logo-3.png";
				
				Image logoImg = ImageIO.read(getClass().getResourceAsStream(logoPath));
				Point logoPosn = um.getLogoPosition();
				int logoYPos = image.getHeight(null) - logoImg.getHeight(null) - logoPosn.y;
				int logoXPos = logoPosn.x;

				if (sku.getLogoForegroundColor() != null)
					logoImg = BImage.colorOverlay(logoImg, sku.getLogoForegroundColor());
				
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
			JLog.error("HC-Logo Error: " + e.getMessage());
			throw e;
		}

		BImage.saveImage(image, extension, path);
		
		running--;
		checkIfAllDone();
		
		} catch (Exception exc) {
			JLog.error("Replication Error: " + exc.getMessage());
			
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			exc.printStackTrace(pw);
			String sStackTrace = sw.toString();
			JLog.error(sStackTrace);
			throw exc;
		}
		return null;
	}
}
