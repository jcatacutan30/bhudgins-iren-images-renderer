package iren.entities;

import java.awt.Dimension;
import java.awt.Point;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import JLog2.JLog;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;

public class JigMeasure {

	private static Map <
		String, // Manufacturer
		Map <
			String, // ProductCode
			Map <
				String, // GroupCode
				Map <
					Integer, // JigIndex
					JigMeasure
				>
			>
		>
	> details = new HashMap<>();
	
	private String manufacturer;
	
	private Dimension size;
	private Point margin;
	private Point offset;
	private Point itemCount;
	private int rotation;
	
	
	public JigMeasure(String mf, Dimension s, Point m, Point o, Point ic, int rot) {
		
		manufacturer = mf;
		size = s;
		margin = m;
		offset = o;
		itemCount = ic;
		rotation = rot;
	}
	
	public Dimension getSize() {
		return size;
	}
	
	public Point getMargin() {
		return margin;
	}
	
	public Point getOffset() {
		return offset;
	}
	
	public Point getItemCount() {
		return itemCount;
	}
	
	public int getRotation() {
		return rotation;
	}
	
	public String getManufacturer() {
		return manufacturer;
	}

	public static Map<Integer, JigMeasure> get(String mf, String prod, String gc) throws Exception {
		
		if (details.size() == 0)
			fetchDetails();
		
		Exception exc = new Exception(mf + " " + prod + " " + gc + " jig measurement does not exist");

        JLog.info("MFG: " + mf);
		
		if (!details.containsKey(mf) || !details.get(mf).containsKey(prod)
			|| (!details.get(mf).get(prod).containsKey(gc)
				&& !details.get(mf).get(prod).containsKey("-"))) {
			throw exc;
		}
		
		if (details.get(mf).get(prod).containsKey(gc))
			return details.get(mf).get(prod).get(gc);
		else
			return details.get(mf).get(prod).get("-");
	}
	
	public static void fetchDetails() throws SQLException {

		String query = "SELECT * FROM `elcell_co_uk_barcode`.`t_jigs` ORDER BY `JigIndex`";
		

		DataQuery dq = new DataQuery(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		dq.query(query);
		
		while (dq.next()) {
			
			String mf = dq.getString("Manufacturer");
			String pd = dq.getString("ProductCode");
			String gc = dq.getString("GroupCode");

			
			if (!details.containsKey(mf))
				details.put(mf, new HashMap<>());
			
			if (!details.get(mf).containsKey(pd))
				details.get(mf).put(pd, new HashMap<>());
			
			if (!details.get(mf).get(pd).containsKey(gc))
				details.get(mf).get(pd).put(gc, new HashMap<>());

			
			Dimension s = new Dimension(
				dq.getInt("Width"), dq.getInt("Height"));
			
			Point m = new Point(
				dq.getInt("MarginX"), dq.getInt("MarginY"));
			
			Point o = new Point(
				dq.getInt("OffsetX"), dq.getInt("OffsetY"));
			
			Point ic = new Point(
				dq.getInt("CountX"), dq.getInt("CountY"));
			
			JigMeasure jm = new JigMeasure(mf, s, m, o, ic, dq.getInt("Rotation"));
			details.get(mf).get(pd).get(gc).put(dq.getInt("JigIndex"), jm);
		}
		
		dq.close();
	}
}
