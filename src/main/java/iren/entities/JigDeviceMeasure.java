package iren.entities;

import java.awt.Dimension;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;

public class JigDeviceMeasure {
	
	private static Map <
		String, // Manufacturer
		Map <
			String, // ProductCode
			Map <
				String, // DeviceCode
				JigDeviceMeasure
			>
		>
	> details = new HashMap<>();

	private String groupCode;
	private int width;
	private int height;
	
	public JigDeviceMeasure(String gc, int w, int h) {
		
		groupCode = gc;
		width = w;
		height = h;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public static JigDeviceMeasure get(String mf, String prod, String dvc) throws Exception {
		
		if (details.size() == 0)
			fetchDetails();
		
		Exception exc = new Exception(mf + " " + prod + " " + dvc + " jig device measurement does not exist");
		
		if (!details.containsKey(mf))
			throw exc;
		
		if (!details.get(mf).containsKey(prod))
			throw exc;
		
		if (!details.get(mf).get(prod).containsKey(dvc))
			throw exc;
		
		return details.get(mf).get(prod).get(dvc);
	}
	
	public static void fetchDetails() throws SQLException {

		String query = "SELECT * FROM `elcell_co_uk_barcode`.`t_jig_devices`";
		
		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);
		
		while (rs.next()) {
			
			String mf = rs.getString("Manufacturer");
			String pd = rs.getString("ProductCode");
			String dv = rs.getString("UnitCode");
			
			if (!details.containsKey(mf))
				details.put(mf, new HashMap<>());
			
			if (!details.get(mf).containsKey(pd))
				details.get(mf).put(pd, new HashMap<>());
			
			JigDeviceMeasure jdm = new JigDeviceMeasure(
				rs.getString("GroupCode"), rs.getInt("Width"), rs.getInt("Height"));
			details.get(mf).get(pd).put(dv, jdm);
		}
		
		Database.close(con, rs);
	}

	public Dimension getSize() {
		return new Dimension(getWidth(), getHeight());
	}
}
