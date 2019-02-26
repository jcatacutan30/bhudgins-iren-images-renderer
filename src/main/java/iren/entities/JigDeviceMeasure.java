package iren.entities;

import java.awt.Dimension;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;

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
	
	private int borderRadius;
	
	private JsonNode extra;
	
	public JigDeviceMeasure(String gc, int w, int h, String xtr) throws IOException {
		
		groupCode = gc;
		width = w;
		height = h;
		
		if (xtr != null && xtr.length() > 0) {
			ObjectMapper mapper = new ObjectMapper();
			extra = mapper.readTree(xtr);
		}
		
		borderRadius = 0;
		
		if (extra != null) {
			
			if (extra.has("BorderRadius"))
				borderRadius = extra.get("BorderRadius").asInt();
		}
	}
	
	public int getBorderRadius() {
		return borderRadius;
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
	
	public JsonNode getExtra() {
		return extra;
	}

	public static synchronized JigDeviceMeasure get(String mf, String prod, String dvc) throws Exception {
		
		if (details.size() == 0)
			fetchDetails();
		
		if (!details.containsKey(mf) || !details.get(mf).containsKey(prod)
				|| !details.get(mf).get(prod).containsKey(dvc))
			fetchDetails();
		
		
		if (!details.containsKey(mf))
			throw new Exception(mf + " jig device measurement does not exist");
		
		if (!details.get(mf).containsKey(prod))
			throw new Exception(mf + " " + prod + " jig device measurement does not exist");
		
		if (!details.get(mf).get(prod).containsKey(dvc))
			throw new Exception(mf + " " + prod + " " + dvc + " jig device measurement does not exist");
		
		JLog.debug(mf + ", " + prod + ", " + dvc + " = " + details.get(mf).get(prod).get(dvc).getBorderRadius());
		
		return details.get(mf).get(prod).get(dvc);
	}
	
	public static synchronized void fetchDetails() throws SQLException {

		String query = "SELECT * FROM `elcell_co_uk_barcode`.`t_jig_devices`";

		DataQuery dq = new DataQuery(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		dq.query(query);
		
		details.clear();
		
		while (dq.next()) {
			
			String mf = dq.getString("Manufacturer");
			String pd = dq.getString("ProductCode");
			String dv = dq.getString("UnitCode");
			
			String gc = dq.getString("GroupCode");
			if (dq.wasNull())
				gc = "-";
			
			String ex = dq.getString("Extra");
			if (dq.wasNull())
				ex = null;
			
			if (!details.containsKey(mf))
				details.put(mf, new HashMap<>());
			
			if (!details.get(mf).containsKey(pd))
				details.get(mf).put(pd, new HashMap<>());
			
			try {
				
				JigDeviceMeasure jdm = new JigDeviceMeasure(
					gc, dq.getInt("Width"), dq.getInt("Height"), ex);
				
				details
					.get(mf)
					.get(pd)
					.put(dv, jdm);
				
			} catch (Exception exc) {
				
				dq.close();

				JLog.error(exc.getMessage());
				JLog.printStackTrace(exc);
				
				SQLException sqlExc = new SQLException();
				sqlExc.initCause(exc);
				throw sqlExc;
			}
		}
		
		dq.close();
	}

	public Dimension getSize() {
		return new Dimension(getWidth(), getHeight());
	}
}
