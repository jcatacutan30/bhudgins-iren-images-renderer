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

public class UnitMeasurement {

	private static Map<String, UnitMeasurement> details = new HashMap<>();
	
	private String unit;
	private String product;

	private int logoSize;
	private SizingCategory sizeCategory;
	private Dimension size;
	private Point logoPosition;
	private Insets insets = new Insets(0, 0, 0, 0);
	
	public UnitMeasurement(String unt, String prod, Dimension sze, String params,
			int logoSze, Point logoPos, SizingCategory sc) {
		
		unit = unt;
		product = prod;
		size = sze;
		logoSize = logoSze;
		logoPosition = logoPos;
		sizeCategory = sc;
		parseParameters(params);
	}
	
	public static Map<String, UnitMeasurement> getDetails() {
		return details;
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

	public String getUnit() {
		return unit;
	}

	public String getProduct() {
		return product;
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

	public SizingCategory getSizeCategory() {
		return sizeCategory;
	}

	public static UnitMeasurement get(String productDevice) throws Exception {
		
		if (details.size() == 0)
			fetchDetails();
		
		if (details.containsKey(productDevice))
			return details.get(productDevice);
		
		throw new Exception(productDevice + " measurement does not exist");
	}
	
	public static void fetchDetails() throws SQLException {

		String query = "SELECT * FROM"
			+ " `replication`.`unit_measurements`"
			+ " WHERE `IsActive` = 1";
		
		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);
		
		while (rs.next()) {
			
			Dimension dm = new Dimension(rs.getInt("Width"), rs.getInt("Height"));
			
			SizingCategory sc = new SizingCategory(
				rs.getInt("WidthCategory"),
				rs.getInt("DesignCategory"), rs.getInt("DesignCategoryNoLogo"),
				rs.getInt("DesignCategoryUpdated"), rs.getInt("DesignCategoryNoLogoUpdated")
			);
			
			Point logoMargin = new Point(rs.getInt("LogoMarginLeft"), rs.getInt("LogoMarginBottom"));
			
			String params = rs.getString("Parameters");
			if (rs.wasNull())
				params = "";
			
			details.put(
				rs.getString("ProductCode") + "-" + rs.getString("UnitCode"),
				new UnitMeasurement(
					rs.getString("UnitCode"), rs.getString("ProductCode"), dm,
					params, rs.getInt("LogoSize"), logoMargin, sc
				)
			);
		}
		
		Database.close(con, rs);
	}
}
