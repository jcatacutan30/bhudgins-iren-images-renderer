package iren.entities;

import java.awt.Dimension;
import java.awt.Point;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;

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
		
		Exception exc = new Exception(mf + " " + prod + " " + gc + " jig device measurement does not exist");
		
		if (!details.containsKey(mf))
			throw exc;
		
		if (!details.get(mf).containsKey(prod))
			throw exc;
		
		if (!details.get(mf).get(prod).containsKey(gc)
				&& !details.get(mf).get(prod).containsKey("-")) {
			throw exc;
		}
		
		if (details.get(mf).get(prod).containsKey(gc))
			return details.get(mf).get(prod).get(gc);
		else
			return details.get(mf).get(prod).get("-");
	}
	
	public static void fetchDetails() throws SQLException {

		String query = "SELECT * FROM `elcell_co_uk_barcode`.`t_jigs` ORDER BY `JigIndex`";
		
		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);
		
		while (rs.next()) {
			
			String mf = rs.getString("Manufacturer");
			String pd = rs.getString("ProductCode");
			String gc = rs.getString("GroupCode");
			
			if (!details.containsKey(mf))
				details.put(mf, new HashMap<>());
			
			if (!details.get(mf).containsKey(pd))
				details.get(mf).put(pd, new HashMap<>());
			
			if (!details.get(mf).get(pd).containsKey(gc))
				details.get(mf).get(pd).put(gc, new HashMap<>());

			
			Dimension s = new Dimension(
				rs.getInt("Width"), rs.getInt("Height"));
			
			Point m = new Point(
				rs.getInt("MarginX"), rs.getInt("MarginY"));
			
			Point o = new Point(
				rs.getInt("OffsetX"), rs.getInt("OffsetY"));
			
			Point ic = new Point(
				rs.getInt("CountX"), rs.getInt("CountY"));
			
			JigMeasure jm = new JigMeasure(mf, s, m, o, ic, rs.getInt("Rotation"));
			details.get(mf).get(pd).get(gc).put(rs.getInt("JigIndex"), jm);
		}
		
		Database.close(con, rs);
	}
}
