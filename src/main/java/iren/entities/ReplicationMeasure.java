package iren.entities;

import java.awt.Dimension;
import java.awt.Insets;
import java.awt.Point;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import JLog2.JLog;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.data.Sku;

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
					
					if (tmp.length == 1) {
						int i = Integer.parseInt(p[1]);
						insets = new Insets(i, i, i, i);
					}
					
					else if (tmp.length == 2) {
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
		
		String error = sku.getProduct() + " " + sku.getDevice() + " replication measurement does not exist";
		
		if (!details.containsKey(sku.getProduct()))
			throw new Exception(error);
		
		if (!details.get(sku.getProduct()).containsKey(sku.getDevice()))
			throw new Exception(error);
		
		return details.get(sku.getProduct()).get(sku.getDevice());
	}
	
	public static void fetchDetails() throws SQLException {

		String query = "SELECT * FROM"
			+ " `replication`.`unit_measurements`"
			+ " WHERE `IsActive` = 1";
		DataQuery dq = new DataQuery(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		dq.query(query);
		
		while (dq.next()) {
			
			String pd = dq.getString("ProductCode");
			String dv = dq.getString("UnitCode");
			
			if (!details.containsKey(pd))
				details.put(pd, new HashMap<>());
			
			Dimension dm = new Dimension(dq.getInt("Width"), dq.getInt("Height"));
			
			RawSizes rsz = new RawSizes(
				dq.getInt("WidthCategory"),
				dq.getInt("DesignCategory"), dq.getInt("DesignCategoryNoLogo"),
				dq.getInt("DesignCategoryUpdated"), dq.getInt("DesignCategoryNoLogoUpdated")
			);
			
			Point lp = new Point(dq.getInt("LogoMarginLeft"), dq.getInt("LogoMarginBottom"));
				
			String params = dq.getString("Parameters");
			if (dq.wasNull())
				params = "";
			
			ReplicationMeasure rm = new ReplicationMeasure(
				dm, rsz, dq.getInt("LogoSize"), lp, params);
			
			details.get(pd).put(dv, rm);
		}
		
		dq.close();
	}
}
