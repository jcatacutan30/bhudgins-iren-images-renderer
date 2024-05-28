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

import org.apache.commons.io.FilenameUtils;

import com.fasterxml.jackson.databind.JsonNode;

import hudgins.bobby.data.BPath;
import hudgins.bobby.data.BProp;
import hudgins.bobby.imaging.BImage;
import hudgins.bobby.data.Sku;
import iren.entities.JigDeviceMeasure;
import iren.entities.PO;
import iren.ui.MainUI;
import iren.ui.controllers.CombiCheckBox;

import JLog2.JLog;

public class LeatherReplicator {
	
	public static void replicate(PO po, int picker) throws Exception {
		
		Sku sku = po.getSku();
		
		JLog.info(sku);

		JLog.debug("RAW IMAGE PATH:");
		JLog.debug(sku.getRawImagePath().toString());
		String imagePath = BPath.fixSeparator(BProp.get("downloadDir"))
				+ sku.getSku()  + "."
				+ FilenameUtils.getExtension(sku.getRawImagePath().toString());
		
		if (sku.isCustomCase()) {
			imagePath = BPath.fixSeparator(BProp.get("downloadDir"))
					+ sku.getSku()  + "-"
					+ po.getSrn() + "."
					+ FilenameUtils.getExtension(sku.getRawImagePath().toString());
			
			imagePath = Paths.get(FilenameUtils.getFullPath(
					BProp.get("downloadDir")), sku.getRawImagePath()
					.toString()).toString();
		}
		
		JLog.error(imagePath);
		BufferedImage img = ImageIO.read(new File(imagePath));
		
		if (img == null)
			throw new Exception("Unable to load " + imagePath);

		String mf = PO.pickerToCountryCode(picker);

		CombiCheckBox ccb = (CombiCheckBox) MainUI.getJComp("combiCheckBox");
		JigDeviceMeasure jdm = JigDeviceMeasure.get(mf, sku.getProduct(), sku.getDevice(), ccb.isSelected());
		
		String savePath = BProp.get("replicationDir").replace("/", File.separator) + sku.getSku() + ".png";
		if (sku.isCustomCase())
			savePath = BProp.get("replicationDir").replace("/", File.separator) + sku.getSku() + "-" + po.getSrn() + ".png";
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
				
				BufferedImage design1stHalf = resize1stHalf(image, design1stHalfWidth, device1stHalfWidth);
				BufferedImage design2ndHalf = resize2ndHalf(image, design1stHalfWidth);
				image = combineHalves(design1stHalf, design2ndHalf);
				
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

		BImage.saveImage(image, "png", savePath, true, 1f);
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
