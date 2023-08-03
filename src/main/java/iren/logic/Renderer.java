package iren.logic;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import javax.imageio.ImageIO;

import JLog2.JLog;

import hudgins.bobby.data.BPath;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Sku;
import hudgins.bobby.imaging.BImage;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import iren.entities.Jig;
import iren.entities.JigDeviceMeasure;
import iren.entities.JigMeasure;
import iren.entities.Product;
import iren.ui.MainUI;
import iren.ui.controllers.CombiCheckBox;

public class Renderer implements Callable<Object> {
	
	private Jig jig;
	
	private static ConcurrentLinkedQueue<Renderer> renderers = new ConcurrentLinkedQueue<>();
	private static AtomicInteger running = new AtomicInteger();
	private static AtomicBoolean isRunning = new AtomicBoolean();
	
	private static List<Future<Object>> futures = new ArrayList<>();
	private static BProgressMonitor bpm;
	
	public static synchronized void addToQueue(Jig j) {
		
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
		running.set(0);
		isRunning.set(false);
		futures = new ArrayList<>();
	}
	
	public static synchronized boolean isRunning() {
		return isRunning.get();
	}
	
	public static List<Future<Object>> getFutures() {
		return futures;
	}
	
	private static synchronized void checkIfDone() {

		if (running.get() == 0 && renderers.size() == 0) {
			isRunning.set(false);
			JLog.debug("Renderers Done");
		}
	}
	
	private static void run() {
		
		isRunning.set(true);
		
		BThread.addCompService(
			new Callable<Object>() {
				@Override
				public Object call() throws Exception {
					
					while (renderers.size() > 0) {
						
						if (running.get() < Integer.parseInt(BProp.get("maxRenderers"))) {
							
							try {
								
								Renderer r = renderers.remove();
								futures.add(BThread.addCompService(r));
								running.incrementAndGet();
								
							} catch (NoSuchElementException e) {

								BThread.sleepSeconds(500);
							}
						}
						else {
							
							BThread.sleepMilliseconds(500);
						}
					}
					
					boolean isDone = false;
					
					while(!isDone) {
						
						isDone = true;
						
						for (Future<Object> ftr : futures) {
							
							if (ftr.isDone()) {
								
								try {
									ftr.get();
								} catch (ExecutionException exc) {
									
									JLog.error("Renderers Checker: " + exc.getCause().getMessage());
									JLog.printStackTrace(exc);
									
								} catch (Exception exc) {
									
									JLog.error("Renderers Checker: " + exc.getMessage());
									JLog.printStackTrace(exc);
								}
							}
							else {
								isDone = false;
							}
						}
						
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
			
			running.decrementAndGet();
			checkIfDone();
		}
		catch (Exception e) {

			JLog.error(e.getMessage());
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
	    
	    boolean isFlipped = false;
		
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
			
			CombiCheckBox ccb = (CombiCheckBox) MainUI.getJComp("combiCheckBox");
			
			String imagePath = BPath.fixSeparator(sku.getReplicatedImagePath().toString());
			BufferedImage tmp = ImageIO.read(new File(imagePath));
			
			JigDeviceMeasure jdm = JigDeviceMeasure.get(jm.getManufacturer(), sku.getProduct(), sku.getDevice(), ccb.isSelected());
			
            JLog.debug("BOBTEST");
            JLog.debug(jdm.getSize());

			BufferedImage img = tmp;
			if (!sku.getProduct().equals(Product.LEATHER_WALLET)) {
				
				Dimension imgSize = jdm.getSize();
				imgSize.width = imgSize.width;// - (jdm.getNmPaddingX() * 2);
				imgSize.height = imgSize.height;// - (jdm.getNmPaddingY() * 2);
				
				img = BImage.fillSizeAndCrop(tmp, imgSize, sku.isFloating());
			}

            JLog.debug("BOBTEST");
            JLog.debug(img.getWidth());
            JLog.debug(img.getHeight());

            if (jdm.isFlipped())
				img = BImage.flipHorizontal(img);
			
			if (jm.getRotation() > 0)
				img = BImage.rotate(img, jm.getRotation());
			
			BufferedImage white;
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
			
			imgPosX = imgPosX - jdm.getNmPaddingX();
			imgPosY = imgPosY - jdm.getNmPaddingY();
			
			if (sku.getProduct().equals(Product.LEATHER_WALLET) &&
					(jig.getGroupCode().equals("L") || jig.getGroupCode().equals("S"))) {
				img = BImage.flipHorizontal(img);
				white = BImage.flipHorizontal(white);
				isFlipped = true;
			}
			else if (sku.getProduct().equals(Product.H68)) {
				img = BImage.flipHorizontal(img);
				white = BImage.flipHorizontal(white);
			}

			if (jdm.getNmBorderRadius() > 0) {
				img = makeRoundedCorner(img, jdm.getNmBorderRadius());
				white = makeRoundedCorner(white, jdm.getNmBorderRadius());
			}
			else {
				img = makeRoundedCorner(img, jdm.getBorderRadius());
				white = makeRoundedCorner(white, jdm.getBorderRadius());
			}
			
			jg2d.drawImage(img, imgPosX, imgPosY, null);
			jg2d2.drawImage(white, imgPosX, imgPosY, null);

			Font impact = new Font("Impact", jg2d2.getFont().getStyle(), fontSize);
			
			jg2d2.setFont(impact.deriveFont((float) fontSize).deriveFont(Font.BOLD));
			if (!sku.isFloating())
				jg2d2.setFont(impact.deriveFont((float) fontSize + 60).deriveFont(Font.BOLD));
			
			String textOverWhite = jm.getManufacturer() + " - " + sku.getProductColor() + " - " + sku.getDevice();
			
			int stringW = jg2d2.getFontMetrics().stringWidth(textOverWhite);
			int stringH = jg2d2.getFontMetrics().getHeight();
			
			
//			if (!jig.getGroupCode().startsWith("X-U-")) {
				
				if (sku.isFloating() && !sku.getProduct().equals(Product.HYBRID_GEL)) {
					jg2d2.setColor(Color.BLACK);
					jg2d2.drawString(textOverWhite,
						(imgPosX + ((img.getWidth(null) / 2) - (stringW / 2))),
						(imgPosY + img.getHeight(null) + fontSize + 40));
				}
				else {
					
					BufferedImage txtImg = new BufferedImage(stringW, stringH, BufferedImage.TYPE_INT_ARGB);
					Graphics2D gTxt = (Graphics2D) txtImg.getGraphics();
					gTxt.setFont(jg2d2.getFont());
					gTxt.setColor(Color.BLACK);
					gTxt.drawString(textOverWhite, 0, stringH);
					
					if (isFlipped)
						txtImg = BImage.flipHorizontal(txtImg);
					
					int txtPosX = imgPosX + ((img.getWidth(null) / 2) - (stringW / 2));
					int txtPosY = imgPosY + ((img.getHeight(null) / 2) + (fontSize / 2));
					
					if (jm.getRotation() == 0) {
						
						txtImg = BImage.rotate(txtImg, 270);
						txtPosX = imgPosX + ((img.getWidth() / 2) - (txtImg.getWidth() / 2));
						txtPosY = imgPosY + ((img.getHeight() / 2) - (txtImg.getHeight() / 2));
					}
					
					try {
						
						jg2d2.drawImage(txtImg, txtPosX, txtPosY, null);
						
					} catch (Exception exc) {
						JLog.error(exc.getMessage());
						JLog.printStackTrace(exc);
					}
					
					//gTxt.dispose();
				}
//			}
			
			jg2d2.setColor(Color.WHITE);
			
			posx -= jm.getOffset().x;
			itemx++;
			skuCtr++;
		} // foreach SKUs

		if (isFlipped) {
			bimg = (BufferedImage) BImage.flipHorizontal(bimg);
			bimg2 = (BufferedImage) BImage.flipHorizontal(bimg2);
		}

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

			StringBuffer sb = new StringBuffer();
			sb.append(outDir);
			sb.append(skuPoName);
			
			String imagePath = outDir + skuPoName + "_" + jig.getGroupCode() + "_" + jig.getIndex() + "-" + jig.getSkus().size() + ".tif";
			BImage.saveImage(bimg, "tif", imagePath, false, 1f);
			
			imagePath = outDir + skuPoName + "_"+ jig.getGroupCode() + "_" + jig.getIndex() + "-" + jig.getSkus().size() + "-W.tif";
			BImage.saveImage(bimg2, "tif", imagePath, false, 1f);
		}
		catch (Exception e) {
			
			JLog.error(e.getMessage());
			jg2d.dispose();
			jg2d2.dispose();
			throw new Exception ("Jig " + jig.getIndex() + " save error - " + e.getMessage(), e);
		}
		
		jg2d.dispose();
		jg2d2.dispose();
		return null;
	}
	
	public static BufferedImage makeRoundedCorner(BufferedImage image, int cornerRadius) {
		
	    int w = image.getWidth();
	    int h = image.getHeight();
	    cornerRadius = cornerRadius * 2;
	    
	    BufferedImage output = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

	    Graphics2D g2 = output.createGraphics();
	    
	    g2.setComposite(AlphaComposite.Src);
	    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
	    g2.setColor(Color.WHITE);
	    g2.fill(new RoundRectangle2D.Float(0, 0, w, h, cornerRadius, cornerRadius));

	    g2.setComposite(AlphaComposite.SrcAtop);
	    g2.drawImage(image, 0, 0, null);
	    g2.dispose();

	    return output;
	}
	
	public static float computeW(float height) {
		return 1f / height;
	}

	public static void setProgressMonitor(BProgressMonitor b) {
		bpm = b;
	}
}
