package iren.logic;

import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.io.FilenameUtils;

import JLog2.JLog;
import QueueProcess.AbstractFacilitator;
import QueueProcess.AbstractWorker;
import hudgins.bobby.data.BProp;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.KillSwitch;
import iren.entities.CustomCase;
import iren.entities.DownloadItem;
import iren.entities.Product;
import iren.entities.RawSizes;
import iren.entities.ReplicationMeasure;

public class DownloadWorker extends AbstractWorker<DownloadItem> {
	
	public static List<String> cache = new ArrayList<>();
	private BProgressMonitor bpm;

	public DownloadWorker(AbstractFacilitator<DownloadItem> facilitator,
			BProgressMonitor bpm) {
		super(facilitator);
		this.bpm = bpm;
	}

	@Override
	protected void process(DownloadItem item) throws Exception {

		if (KillSwitch.isOn())
			return;
		
		bpm.updateSubStatus("Downloading " + item.getSku() + " image");
		
		String extension = ".jpg";
		if (item.getSku().isFloating())
			extension = ".png";
		
		RawSizes rsz = null;
		String imagePath1 = null;
		String imagePath2 = null;
		
	
		if (item.getSku().getProduct().equals(Product.LEATHER_WALLET)) {
			imagePath1 = item.getSku().getFamily() + "/" + item.getSku().getDesign() + "/"
					+ item.getSku().getProduct() + "-" + item.getSku().getColor() + "-"
					+ item.getSku().getDevice() + extension;
			imagePath2 = imagePath1;
		}
		else {
			rsz = ReplicationMeasure.get(item.getSku()).getRawSizes();
			imagePath1 = item.getSku().getFamily() + "/" + item.getSku().getDesign() + "/"
					+ rsz.getWidthCategory() + "-" + rsz.getDesignCategoryUpdated(item.getSku()) + extension;
			imagePath2 = item.getSku().getFamily() + "/" + item.getSku().getDesign() + "/"
					+ rsz.getWidthCategory() + "-" + rsz.getDesignCategory(item.getSku()) + extension;
		}
		
		
		String basePath = BProp.get("imgPath");
		String altBasePath = BProp.get("imgPath");
		
		if (item.getSku().isCustomCase()) {
			
			basePath = BProp.get("ccaseImgPath");
			altBasePath = BProp.get("alternateCcaseImgPath");
			
			imagePath1 = CustomCase.getImagePath(item.getSrn());
			if (imagePath1.startsWith("http"))
				basePath = "";

			imagePath2 = imagePath1;
		}

        
        
        Path rawPath1 = Paths.get(FilenameUtils.getFullPath(BProp.get("downloadDir")), imagePath1);
        Path rawPath2 = Paths.get(FilenameUtils.getFullPath(BProp.get("downloadDir")), imagePath2);
        String path = basePath + imagePath1;
        
        // Check if file 1 already exists in local | Skip download if file 1 exists
        if (isHttpOrFileOk(rawPath1.toString())) {
            JLog.debug("Existing | Skip Download | " + rawPath1.toString());
            item.getSku().setRawImagePath(Paths.get(imagePath1));
            return;
        }
        // Check if file 2 already exists in local | Skip download if file 2 exists
        else if (isHttpOrFileOk(rawPath2.toString())) {
            JLog.debug("Existing | Skip Download | " + rawPath2.toString());
			item.getSku().setRawImagePath(Paths.get(imagePath2));
            return;
        }
        // File does not exist in local | Determine URL and check if valid HTTP 200 OK
        else {
            item.getSku().setRawImagePath(Paths.get(imagePath1));
            if (!isHttpOrFileOk(path)) {
                path = altBasePath + imagePath2;
                if (!isHttpOrFileOk(path))
                    throw new Exception("Unable to find image " + item.getSku().getSku() + " - " + path);
                item.getSku().setRawImagePath(Paths.get(imagePath2));
            }
        }


		Path dstPath = Paths.get(FilenameUtils.getFullPath(
            BProp.get("downloadDir")), item.getSku().getRawImagePath().toString());

		
		if (!item.getSku().isCustomCase()) {
			FloorManager.addToQueue(Paths.get(FilenameUtils.getFullPath(BProp.get("downloadDir")),
					item.getSku().getFamily()));
		}
		else {
			FloorManager.addToQueue(Paths.get(FilenameUtils.getFullPath(
					BProp.get("downloadDir")), item.getSku().getRawImagePath().getParent().toString()));
		}

        this.downloadFile(path, dstPath);
	}

    private void downloadFile(String path, Path dstPath) throws Exception {

        JLog.debug("DOWNLOADING: " + path);
        
        // Create destination path if it does not exist
		if (!dstPath.toFile().exists())
            Files.createDirectories(dstPath.getParent());
        

        // If path starts with http, use http downloader
        // Else use file copy
		if (path.startsWith("http")) {
            
            InputStream in = null;
            URL url = new URL(path);
            
            try {
                in = url.openStream();
                Files.copy(in, dstPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                in.close();
                throw new Exception("Unable to download " + url.getPath(), e);
            }

            if (in != null)
                in.close();
        }
        else {
            
            try {
                Files.copy(Paths.get(path), dstPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                throw new Exception("Unable to download " + path, e);
            }
        }
    }

    public static Boolean isHttpOrFileOk(String path) throws Exception {

        JLog.debug("CHECKING: " + path);

        if (path.startsWith("http")) {
            URL url = new URL(path);
            HttpURLConnection huc =  (HttpURLConnection) url.openConnection();
            huc.setRequestMethod("HEAD");
            return (huc.getResponseCode() == HttpURLConnection.HTTP_OK);
        }
		else {
            return new File(path.toString()).exists();
        }
    }
	
	@Override
	protected void processBatch(Collection<DownloadItem> item) throws Exception {
		for (DownloadItem di : item) process(di);
	}
}
