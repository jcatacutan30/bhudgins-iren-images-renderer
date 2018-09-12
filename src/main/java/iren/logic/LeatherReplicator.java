package iren.logic;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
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

		Dimension newSize = new Dimension(img.getWidth(), jdm.getSize().height);
		Image image = BImage.resize(img, newSize, true);
		
		try {
			
			JsonNode flap = jdm.getExtra();
			flap = flap.path("flap");
			
			Dimension deviceSize = new Dimension(
					jdm.getWidth(), jdm.getHeight());

			int flapTop = flap.path("top").asInt();
			Dimension flapSize = new Dimension(
					flap.path("width").asInt(), flap.path("height").asInt());
			
			int designOffsetX = (deviceSize.width - image.getWidth(null)) / 2;
			int device1stHalfWidth = (deviceSize.width - flapSize.width) / 2;
			int design1stHalfWidth = device1stHalfWidth - designOffsetX;
			
			Image design1stHalf = resize1stHalf(image, design1stHalfWidth, device1stHalfWidth);
			Image design2ndHalf = resize2ndHalf(image, design1stHalfWidth);
			
			image = combineHalves(design1stHalf, design2ndHalf);
			image = applyFlap(image, flapSize, flapTop);
			
		} catch (Exception exc) {
			
			throw new Exception("Leather resize error", exc);
		}

		BImage.saveImage(image, "png", savePath, true);
		FloorManager.addToQueue(Paths.get(savePath));
	}	
	
	private static Image applyFlap(Image dsn, Dimension flap, int flapTop) throws IOException {
		
		BufferedImage img = new BufferedImage(dsn.getWidth(null), dsn.getHeight(null), BufferedImage.TYPE_INT_ARGB);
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
	
	private static Image combineHalves(Image img1, Image img2) {
		
		BufferedImage img = new BufferedImage(
				img1.getWidth(null) + img2.getWidth(null),
				img1.getHeight(null), BufferedImage.TYPE_INT_ARGB);
		
		Graphics2D g = img.createGraphics();
		g.drawImage(img1, 0, 0, null);
		g.drawImage(img2, img1.getWidth(null), 0, null);
		g.dispose();
		
		return img;
	}
	
	private static Image resize1stHalf(Image img, int designWidth, int deviceWidth) {
		
		Image newImg = BImage.crop(img, new Point(),
				new Dimension(designWidth, img.getHeight(null)), true);
		return BImage.resize(newImg,
				new Dimension(deviceWidth, img.getHeight(null)), true);
	}
	
	private static Image resize2ndHalf(Image img, int design1stHalfWidth) {
		
		int width2nd = img.getWidth(null) - design1stHalfWidth;
		
		Image newImg = BImage.crop(img, new Point(design1stHalfWidth, 0),
				new Dimension(width2nd, img.getHeight(null)), true);
		
		return BImage.resize(newImg,
				new Dimension(width2nd, img.getHeight(null)), true);
	}

}
