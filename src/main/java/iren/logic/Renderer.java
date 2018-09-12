package iren.logic;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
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
import iren.entities.Jig;
import iren.entities.JigDeviceMeasure;
import iren.entities.JigMeasure;
import iren.entities.Product;
import iren.entities.Sku;

public class Renderer implements Callable<Object> {
	
	private Jig jig;
	
	private static ConcurrentLinkedQueue<Renderer> renderers = new ConcurrentLinkedQueue<>();
	private static int running = 0;
	private static boolean isRunning = false;
	
	private static List<Future<Object>> futures = new ArrayList<>();
	private static BProgressMonitor bpm;
	
	public static void addToQueue(Jig j) {
		
		j.setIndex(renderers.size() + 1);
		renderers.add(new Renderer(j));
		bpm.incrementTotalProgress();
		futures = new ArrayList<>();
		
		if (!isRunning())
			run();
	}

	public static void stop() {
		
		renderers = new ConcurrentLinkedQueue<>();
		for (Future<Object> ftr : getFutures())
			ftr.cancel(true);
		reset();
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
		
		try {
			
			bpm.updateSubStatus("Jig " + jig.getIndex());
			
			renderLayers(jig.getMeasurement());
			bpm.incrementProgress();
			
			running--;
			if (running == 0 && renderers.size() == 0)
				isRunning = false;
		}
		catch (Exception e) {

			bpm.incrementProgress();
			throw new Exception("Render error - " + e.getMessage());
		}
		
		return null;
	}
	
	private Map<Integer, BufferedImage> renderLayers(Map<Integer, JigMeasure> jms) throws Exception {
		
		
		Dimension jSize = jms.get(0).getSize();
		int fontSize = BProp.getInt("jig_font_size");
		
		//
		// DesignJig
		//
		BufferedImage bimg = new BufferedImage(
			jSize.width, jSize.height, BufferedImage.TYPE_INT_RGB);
		
		Graphics2D jg2d = bimg.createGraphics();
		jg2d.setColor(Color.WHITE);
		jg2d.fillRect(0, 0, jSize.width, jSize.height);
		
		
		//
		// WhiteJig
		//
		BufferedImage bimg2 = new BufferedImage(
			jSize.width, jSize.height, BufferedImage.TYPE_INT_RGB);
		
		Graphics2D jg2d2 = bimg2.createGraphics();
		jg2d2.setColor(Color.WHITE);
		jg2d2.fillRect(0, 0, jSize.width, jSize.height);
	    
		
	    int skuCtr = 0;
	    int jigIndex = 0;
		
		JigMeasure jm = jms.get(jigIndex);
	    int itemx = 1;
		int posx = jm.getSize().width - jm.getMargin().x;
		int posy = jm.getSize().height - jm.getMargin().y;
	    
		for (Sku sku : jig.getSkus()) {
			
			if (skuCtr == jm.getItemCount().x * jm.getItemCount().y) {
				
				skuCtr = 0;
				jigIndex++;
				jm = jms.get(jigIndex);
				
				itemx = 1;
				posx = jm.getSize().width - jm.getMargin().x;
				posy = jm.getSize().height - jm.getMargin().y;
			}
			
			if (itemx > jm.getItemCount().x) {
				posx = jm.getSize().width - jm.getMargin().x;
				posy -= jm.getOffset().y;
				itemx = 1;
			}
			
			String imagePath = BPath.fixSeparator(sku.getReplicatedImagePath().toString());
			BufferedImage tmp = ImageIO.read(new File(imagePath));
			
			JigDeviceMeasure jdm = JigDeviceMeasure.get(jm.getManufacturer(), sku.getProduct(), sku.getDevice());
			
			Image img = tmp;
			if (!sku.getProduct().equals(Product.LEATHER_WALLET))
				img = BImage.fillSizeAndCrop(tmp, jdm.getSize(), sku.isFloating());
			
			if (jm.getRotation() == 90)
				img = BImage.rotate90Degrees(img);
			
			Image white;
			if ( (sku.isFloating() && !sku.getProduct().equals(Product.HYBRID_GEL))
					|| sku.getProduct().equals(Product.LEATHER_WALLET)) {
				white = BImage.colorOverlay(img, new Color(255, 170, 170), true);
			}
			else {
				white = new BufferedImage(img.getWidth(null), img.getHeight(null), BufferedImage.TYPE_INT_ARGB);
				Graphics2D gw = (Graphics2D) white.getGraphics();
				gw.setColor(new Color(255, 170, 170));
				gw.fillRect(0, 0, white.getWidth(null), white.getHeight(null));
				gw.dispose();
			}
			
			int imgPosX = posx - img.getWidth(null);
			int imgPosY = posy - img.getHeight(null);
			
			jg2d.drawImage(img, imgPosX, imgPosY, null);
			jg2d2.drawImage(white, imgPosX, imgPosY, null);

			Font impact = new Font("Impact", jg2d2.getFont().getStyle(), fontSize);
			
			jg2d2.setFont(impact.deriveFont((float) fontSize).deriveFont(Font.BOLD));
			if (!sku.isFloating())
				jg2d2.setFont(impact.deriveFont((float) fontSize + 60).deriveFont(Font.BOLD));
			
			int stringW = jg2d2.getFontMetrics().stringWidth(sku.getDevice());
			
			if (sku.isFloating() && !sku.getProduct().equals(Product.HYBRID_GEL)) {
				jg2d2.setColor(Color.BLACK);
				jg2d2.drawString(sku.getDevice(),
					(imgPosX + ((img.getWidth(null) / 2) - (stringW / 2))),
					(imgPosY + img.getHeight(null) + fontSize + 40));
			}
			else {
				jg2d2.setColor(Color.BLACK);
				jg2d2.drawString(sku.getDevice(),
					(imgPosX + ((img.getWidth(null) / 2) - (stringW / 2))),
					(imgPosY + (img.getHeight(null) / 2) + (fontSize / 2)));
			}
			jg2d2.setColor(Color.WHITE);
			
			posx -= jm.getOffset().x;
			itemx++;
			skuCtr++;
		} // foreach SKUs

		try {
			
			List<String> skuPos = new ArrayList<>();
			String skuPoName = "";
			for(Sku sku : jig.getSkus()) {
				String skuPo = sku.getDevice();
				if (!skuPos.contains(skuPo)) {
					skuPos.add(skuPo);
					if (skuPoName.length() > 0)
						skuPoName += ",";
					skuPoName += skuPo;
				}
			}
			
			String outDir = BPath.fixSeparator(BProp.get("outputDir"));
			String imagePath = outDir + skuPoName + "_" + jig.getGroupCode() + "_" + jig.getIndex() + "-" + jig.getSkus().size() + ".tif";
			BImage.saveImage(bimg, "tif", imagePath, false);
			imagePath = outDir + skuPoName + "_"+ jig.getGroupCode() + "_" + jig.getIndex() + "-" + jig.getSkus().size() + "-W.tif";
			BImage.saveImage(bimg2, "tif", imagePath, false);
		}
		catch (Exception e) {
			
			jg2d.dispose();
			jg2d2.dispose();
			throw new Exception ("Jig " + jig.getIndex() + " save error - " + e.getMessage());
		}
		
		jg2d.dispose();
		jg2d2.dispose();
		return null;
	}

	public static void setProgressMonitor(BProgressMonitor b) {
		bpm = b;
	}
}
