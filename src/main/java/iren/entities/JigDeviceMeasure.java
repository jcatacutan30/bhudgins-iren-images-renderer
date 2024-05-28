package iren.entities;

import java.awt.Dimension;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import JLog2.JLog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;

public class JigDeviceMeasure {
	
	private static Map <
		String, // Manufacturer
		Map <
			String, // ProductCode
			Map <
				String, // Device
				Map<
					String, // GroupCode
					JigDeviceMeasure
				>
			>
		>
	> details = new HashMap<>();

	private String groupCode;
	private int width;
	private int height;
	
	private int borderRadius;
    private boolean flip = false;
	private boolean topCropped = false;
	
	private int nmBorderRadius = 0;
	private int nmPaddingX = 0;
	private int nmPaddingY = 0;
	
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
			
			if (extra.has("NonMasked")) {
				
				JsonNode nmNode = extra.get("NonMasked");
				
				if (nmNode.has("Padding")) {
					
					JsonNode nmPaddingNode = nmNode.get("Padding");
					
					if (nmPaddingNode.has("X"))
						nmPaddingX = nmPaddingNode.get("X").asInt();
					if (nmPaddingNode.has("Y"))
						nmPaddingY = nmPaddingNode.get("Y").asInt();
				}
				
				if (nmNode.has("BorderRadius"))
					nmBorderRadius = nmNode.get("BorderRadius").asInt();
					
			}
			
			if (extra.has("Flip"))
				flip = extra.get("Flip").asBoolean();
			
			if (extra.has("TopCropped"))
				topCropped = extra.get("TopCropped").asBoolean();
		}
	}
	
	public int getNmPaddingX() {
		return nmPaddingX;
	}
	
	public int getNmPaddingY() {
		return nmPaddingY;
	}
	
	public int getNmBorderRadius() {
		return nmBorderRadius;
	}
	
	public int getBorderRadius() {
		return borderRadius;
	}

    public boolean isFlipped() {
        return flip;
    }

    public boolean isTopCropped() {
        return topCropped;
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

	public static synchronized JigDeviceMeasure get(String mf, String prod, String dvc, boolean isCombi) throws Exception {
		
		if (details.size() == 0)
			fetchDetails();
		
		
		if (!details.containsKey(mf))
			throw new Exception(mf + " jig device measurement does not exist");
		
		if (!details.get(mf).containsKey(prod))
			throw new Exception(mf + " " + prod + " jig device measurement does not exist");
		
		if (!details.get(mf).get(prod).containsKey(dvc))
			throw new Exception(mf + " " + prod + " " + dvc + " jig device measurement does not exist");


		ArrayList<String> codeList = new ArrayList<>(details.get(mf).get(prod).get(dvc).keySet());
		String groupCodes = Arrays.toString(codeList.toArray(new String[] {}));
		JLog.debug("Available Group Codes:" + groupCodes);
		
		String groupCode = "-";
		if (!isCombi)
			groupCode = dvc;
		else if (!details.get(mf).get(prod).get(dvc).containsKey(groupCode)
				&& groupCode.equals("-")) {
			groupCode = codeList.get(0);
		}
		
		if (!details.get(mf).get(prod).get(dvc).containsKey(groupCode))
			throw new Exception(mf + " " + prod + " " + dvc + " " + groupCode + " jig device measurement does not exist");

		
		JLog.debug("JigDeviceMeasure: " + mf + ", " + prod + ", " + groupCode + ", " + dvc + " , " + isCombi);
		
		return details.get(mf).get(prod).get(dvc).get(groupCode);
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
			
			if (!details.get(mf).get(pd).containsKey(dv))
				details.get(mf).get(pd).put(dv, new HashMap<>());
			
			try {
				
				JigDeviceMeasure jdm = new JigDeviceMeasure(
					gc, dq.getInt("Width"), dq.getInt("Height"), ex);
				
				details
					.get(mf)
					.get(pd)
					.get(dv)
					.put(gc, jdm);
				
			} catch (Exception exc) {
				
				dq.close();

				JLog.debug("Extra: " + ex);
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
