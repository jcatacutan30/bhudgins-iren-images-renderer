package iren.logic;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

import javax.imageio.ImageIO;

import com.fasterxml.jackson.databind.JsonNode;

import hudgins.bobby.data.BPath;
import hudgins.bobby.data.BProp;
import hudgins.bobby.imaging.BImage;
import hudgins.bobby.logging.JLog;
import iren.entities.JigDeviceMeasure;
import iren.entities.Sku;

public class LeatherReplicator {
	
	public static void replicate(Sku sku, String poLocation) throws Exception {

		String imagePath = BPath.fixSeparator(BProp.get("downloadDir")) + sku.getRawImagePath().toString();
		BufferedImage img = ImageIO.read(new File(imagePath));
		
		if (img == null)
			throw new Exception("Unable to load " + imagePath);

		JigDeviceMeasure jdm = JigDeviceMeasure.get(poLocation, sku.getProduct(), sku.getDevice());
		
		String savePath = BProp.get("replicationDir").replace("/", File.separator) + sku.getSku() + ".png";
		sku.setReplicatedImagePath(Paths.get(savePath));

		BufferedImage image = null;
		
		try {

			Dimension deviceSize = new Dimension(
					jdm.getWidth(), jdm.getHeight());

			JsonNode flap = jdm.getExtra();
			Dimension flapSize = new Dimension();

			if (flap != null) {
				
				flap = flap.path("flap");
				flapSize = new Dimension(
						flap.path("width").asInt(), flap.path("height").asInt());
			}

			Dimension newSize = new Dimension(jdm.getSize().width, jdm.getSize().height);
			image = BImage.resize(img, newSize, true);
			// BufferedImage image = BImage.resize(img, jdm.getSize(), true);
			
			int designOffsetX = (deviceSize.width - image.getWidth()) / 2;
			int device1stHalfWidth = (deviceSize.width - flapSize.width) / 2;
			int design1stHalfWidth = device1stHalfWidth - designOffsetX;

			try {
				
				JLog.debug("Test 1");
				BufferedImage design1stHalf = resize1stHalf(image, design1stHalfWidth, device1stHalfWidth);
				JLog.debug("Test 2");
				BufferedImage design2ndHalf = resize2ndHalf(image, design1stHalfWidth);
				JLog.debug("Test 3");
				image = combineHalves(design1stHalf, design2ndHalf);
				JLog.debug("Test 4");
				
			} catch (Exception exc) {
				JLog.printStackTrace(exc);
				throw exc;
			}
			
			JLog.debug("NewSize: " + image.getWidth() + ", " + image.getHeight());
			
			if (flap != null)
				image = applyFlap(image, flapSize, flap.path("top").asInt());
			
		} catch (Exception exc) {
			
			throw new Exception("Leather resize error", exc);
		}

		BImage.saveImage(image, "png", savePath, true);
		FloorManager.addToQueue(Paths.get(savePath));
	}	
	
	private static BufferedImage applyFlap(BufferedImage dsn, Dimension flap, int flapTop) throws IOException {
		
		BufferedImage img = new BufferedImage(dsn.getWidth(), dsn.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();

		
		g.setBackground(new Color(255, 255, 255, 255));
		g.drawImage(dsn, 0, 0, null);

		g.setComposite(AlphaComposite.Clear);
		// g.setColor(new Color(255));
		g.fillRect(img.getWidth() - flap.width, 0,
				flap.width, flapTop);
		g.fillRect(img.getWidth() - flap.width, flapTop + flap.height,
				flap.width, img.getHeight() - flapTop - flap.height);
		
		return img;
	}
	
	private static BufferedImage combineHalves(BufferedImage img1, BufferedImage img2) {
		
		BufferedImage img = new BufferedImage(
				img1.getWidth() + img2.getWidth(),
				img1.getHeight(), BufferedImage.TYPE_INT_ARGB);
		
		Graphics2D g = img.createGraphics();
		g.drawImage(img1, 0, 0, null);
		g.drawImage(img2, img1.getWidth(), 0, null);
		g.dispose();
		
		return img;
	}
	
	private static BufferedImage resize1stHalf(BufferedImage img, int designWidth, int deviceWidth) throws Exception {
		
		BufferedImage newImg = BImage.crop(img, new Point(),
				new Dimension(designWidth, img.getHeight()), true);
		
		return BImage.resize(newImg,
				new Dimension(deviceWidth, img.getHeight()), true);
	}
	
	private static BufferedImage resize2ndHalf(BufferedImage img, int design1stHalfWidth) throws Exception {

		int width2nd = img.getWidth() - design1stHalfWidth;

		BufferedImage newImg = BImage.crop(img, new Point(design1stHalfWidth, 0),
				new Dimension(width2nd, img.getHeight()), true);

		return BImage.resize(newImg,
				new Dimension(width2nd, img.getHeight()), true);
	}

}
