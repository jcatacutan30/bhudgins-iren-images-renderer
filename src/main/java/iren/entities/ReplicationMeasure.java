package iren.entities;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Point;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;

public class ReplicationMeasure {

	private static Map<
		String, // ProductCode
		Map <
			String, // DeviceCode
			ReplicationMeasure
		>
	> details = new HashMap<>();

	private int logoSize;
	private Point logoPosition;
	private Dimension size;
	private Insets insets = new Insets(0, 0, 0, 0);
	private RawSizes rawSizes;
	
	public ReplicationMeasure(Dimension dm, RawSizes rs,
			int ls, Point lp, String params) {
		
		size = dm;
		rawSizes = rs;
		
		logoSize = ls;
		logoPosition = lp;
		
		parseParameters(params);
	}
	
	private void parseParameters(String params) {
		
		String[] splitted = params.split(";");
		
		for (String param : splitted) {
		
			String[] p = param.split(":");
			
			switch (p[0]) {
			
				// Padding
				case "P":
					
					String[] tmp = p[1].split(",");
					
					if (p.length == 1) {
						int i = Integer.parseInt(p[1]);
						insets = new Insets(i, i, i, i);
					}
					
					else if (p.length == 2) {
						insets = new Insets(
							Integer.parseInt(tmp[0]),
							Integer.parseInt(tmp[1]),
							Integer.parseInt(tmp[0]),
							Integer.parseInt(tmp[1])
						);
					}
						
					else {
						insets = new Insets(
							Integer.parseInt(tmp[0]),
							Integer.parseInt(tmp[1]),
							Integer.parseInt(tmp[2]),
							Integer.parseInt(tmp[3])
						);
					}
					
					break;
					
				default:
					
					break;	
			}
		}
	}

	public Dimension getSize() {
		return size;
	}
	
	public Insets getInsets() {
		return insets;
	}

	public int getLogoSize() {
		return logoSize;
	}

	public Point getLogoPosition() {
		return logoPosition;
	}

	public RawSizes getRawSizes() {
		return rawSizes;
	}

	public static ReplicationMeasure get(Sku sku) throws Exception {
		
		if (details.size() == 0)
			fetchDetails();
		
		Exception exc = new Exception(sku.getProduct() + " " + sku.getDevice() + " replication measurement does not exist");
		
		if (!details.containsKey(sku.getProduct()))
			throw exc;
		
		if (!details.get(sku.getProduct()).containsKey(sku.getDevice()))
			throw exc;
		
		return details.get(sku.getProduct()).get(sku.getDevice());
	}
	
	public static void fetchDetails() throws SQLException {

		String query = "SELECT * FROM"
			+ " `replication`.`unit_measurements`"
			+ " WHERE `IsActive` = 1";
		
		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);
		
		while (rs.next()) {
			
			String pd = rs.getString("ProductCode");
			String dv = rs.getString("UnitCode");
			
			if (!details.containsKey(pd))
				details.put(pd, new HashMap<>());
			
			Dimension dm = new Dimension(rs.getInt("Width"), rs.getInt("Height"));
			
			RawSizes rsz = new RawSizes(
				rs.getInt("WidthCategory"),
				rs.getInt("DesignCategory"), rs.getInt("DesignCategoryNoLogo"),
				rs.getInt("DesignCategoryUpdated"), rs.getInt("DesignCategoryNoLogoUpdated")
			);
			
			Point lp = new Point(rs.getInt("LogoMarginLeft"), rs.getInt("LogoMarginBottom"));
			
			String params = rs.getString("Parameters");
			if (rs.wasNull())
				params = "";
			
			ReplicationMeasure rm = new ReplicationMeasure(
				dm, rsz, rs.getInt("LogoSize"), lp, params);
			
			details.get(pd).put(dv, rm);
		}
		
		Database.close(con, rs);
	}
}
