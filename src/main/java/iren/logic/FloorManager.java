package iren.logic;

import java.nio.file.Path;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.apache.commons.io.FileUtils;

import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;

public class FloorManager {

	private static ConcurrentLinkedQueue<Path> queue = new ConcurrentLinkedQueue<>();
	private static BProgressMonitor bpm = null;

	public synchronized static void addToQueue(Path path) {
		if (!queue.contains(path))
			queue.add(path);
	}
	
	public static void clean() {
		
		while (!queue.isEmpty()) {
			
			Path path = queue.remove();
			
			
			try {
				if (bpm != null)
					bpm.updateSubStatus(path.getFileName().toString());
				FileUtils.forceDelete(path.toFile());
			} catch (Exception e) {
				JLog.error("Unable to delete " + path.toString());
				JLog.printStackTrace(e);
			}
		}
	}
	
	public static void setBpm(BProgressMonitor b) {
		bpm = b;
	}
}
