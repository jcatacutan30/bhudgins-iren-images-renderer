package iren.logic;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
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
import iren.entities.Jig;
import iren.entities.Sku;

public class Renderer implements Callable<Object> {
	
	private Jig jig;
	
	private static ConcurrentLinkedQueue<Renderer> renderers = new ConcurrentLinkedQueue<>();
	private static int running = 0;
	private static boolean isRunning = false;
	
	private static List<Future<Object>> futures = new ArrayList<>();
	
	public static void addToQueue(Jig j) {
		
		j.setIndex(renderers.size());
		renderers.add(new Renderer(j));
		
		if (!isRunning())
			run();
	}
	
	public static void reset() {
		renderers = new ConcurrentLinkedQueue<>();
		running = 0;
		isRunning = false;
		futures = new ArrayList<>();
	}
	
	public static boolean isRunning() {
		return isRunning;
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
					
					while (isRunning) {
						
						if (running < Integer.parseInt(BProp.get("maxRenderers"))) {
							
							try {
								
								Renderer r = renderers.remove();
								futures.add(BThread.addCompService(r));
								running++;
								
							} catch (NoSuchElementException e) {

								BThread.sleepSeconds(500);
							}
						}
						
						BThread.sleepMilliseconds(500);
					}
					
					return null;
				}
			}
		);
	}
	
	public Renderer(Jig j) {
		jig = j;
	}

	@Override
	public Object call() throws Exception {
		
		int marginx = BProp.getInt("jig_margin_x");
		int marginy = BProp.getInt("jig_margin_y");
		
		int offsetx = BProp.getInt("jig_offset_x");
		int offsety = BProp.getInt("jig_offset_y");
		
		int countx = BProp.getInt("jig_count_x");
		int itemx = 1;
		
		int jigW = BProp.getInt("jig_width");
		int jigH = BProp.getInt("jig_height");
		
		int posx = jigW - marginx;
		int posy = jigH - marginy;
		
		BufferedImage bimg = new BufferedImage(
			jigW, jigH, BufferedImage.TYPE_INT_ARGB
		);
		
		Graphics2D jg2d = bimg.createGraphics();
		jg2d.setColor(Color.WHITE);
		jg2d.fillRect(0, 0, bimg.getWidth(), bimg.getHeight());
		
	    AffineTransform at = new AffineTransform();
	    // at.rotate(Math.toRadians(90.0), jigW / 2, jigH / 2);
	    jg2d.transform(at);
		
		for (Sku sku : jig.getSkus()) {
			
			if (itemx > countx) {
				posx = jigW - marginx;
				posy -= offsety;
				itemx = 1;
			}
			
			String imagePath = BPath.fixSeparator(sku.getReplicatedImagePath().toString());
			BufferedImage tmp = ImageIO.read(new File(imagePath));
			Image rotated = BImage.rotate90Degrees(tmp);
			
			int imgPosX = posx - rotated.getWidth(null);
			int imgPosY = posy - rotated.getHeight(null);
			jg2d.drawImage(rotated, imgPosX, imgPosY, null);
			
			posx -= offsetx;
			itemx++;
		}

		try {
			String imagePath = "output/jig-" + jig.getIndex() + ".tif";
			JLog.debug("Saving image to " + imagePath);
			BImage.saveImage(bimg, "TIFF", imagePath);
			JLog.debug("Image saved");
		}
		catch (Exception e) {
			JLog.error(e.getMessage());
		}
		
		jg2d.dispose();
		
		running--;
		if (running == 0 && renderers.size() == 0)
			isRunning = false;
		
		return bimg;
	}
}
