package iren.entities;

import java.awt.Color;
import java.nio.file.Path;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;

public class Sku {

	private String sku;
	private String[] sms;
	
	private String product;
	private String color;
	private String device;
	private String family;
	private String design;
	
	private boolean withLogo;
	private boolean isFloating;
	private Color logoForegroundColor = null;
	private Color logoBackgroundColor = null;
	private Path rawImagePath;
	private Path replicatedImagePath;
	
	private boolean isCustomCase;
	
	private String poNumber;
	
	// private ReplicationMeasure unitMeasure;
	
	public Sku (String s, String p) throws Exception {
		
		this(s);
		poNumber = p;
	}
	

	public Sku (String s) throws Exception {
		
		sms = s.split("-");
		
		sku = s;
		setProductColor();
		device = sms[1];
		family = sms[2];
		design = sms[3];
		
		try {
			
			getDetails();
			
		} catch (Exception e) {
			
			throw new Exception("SKU Details Fetch Error: " + s + System.lineSeparator() + e.getMessage(), e);
		}
		
	}
	
	private void setProductColor() {
		
		if (sms[0].equals("HC")) {
			product = "HC";
			color = "CR";
		}
		else {
			product = sms[0].substring(1, 3);
			color = sms[0].substring(3, 5);
		}
	}
	
	private void getDetails() throws Exception {
		
		String query = "SELECT"
				+ " `WithLogo`, `IsFloating`,"
				+ " `ForegroundColor`, `BackgroundColor`,"
				+ " `brands`.`IsCustom`"
			+ " FROM `headcase`.`tblDesigns`"
			+ " LEFT JOIN `replication`.`design_logo_colors`"
				+ " USING (`DesignID`)"
			+ " LEFT JOIN `cfxb2b_db`.`lineups_brand` USING (`LineupID`)"
			+ " LEFT JOIN `cfxb2b_db`.`brands` USING (`BrandID`)"
			+ " WHERE"
				+ " `LineupID` IN ("
					+ " SELECT `LineupID`"
					+ " FROM `headcase`.`tblLineups`"
					+ " WHERE"
					+ " `LineupLabel` = '" + getFamily() + "'"
						+ " AND `LineupStatus` = 1"
				+ " )"
				+ " AND `DesignStatus` = 1"
				+ " AND `DesignLabel` = '" + getDesign() + "'";

		DataQuery dq = new DataQuery(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		dq.query(query);

		int count = 0;
		while (dq.next()) {
			
			withLogo = dq.getBoolean("WithLogo");
			isFloating = dq.getBoolean("IsFloating");
	
			String fHex = dq.getString("ForegroundColor");
			if (!dq.wasNull() && fHex.length() > 0)
				logoForegroundColor = Color.decode("#" + fHex.replace("#", "").toUpperCase().trim());
	
			String bHex = dq.getString("BackgroundColor");
			if (!dq.wasNull() && bHex.length() > 0)
				logoBackgroundColor = Color.decode("#" + bHex.replace("#", "").toUpperCase().trim());
			if (isFloating)
				logoBackgroundColor = new Color(0, 0, 0, 0);
			
			isCustomCase = dq.getBoolean("IsCustom");
			if (dq.wasNull())
				isCustomCase = false;
			
			count++;
		}
		
		dq.close();
		
		if (count < 1)
			throw new Exception("Did not find '" + getFamily() + "-" + getDesign() + "' or not active");
	}
	
	public Color getLogoForegroundColor() {
		return logoForegroundColor;
	}
	
	public Color getLogoBackgroundColor() {
		return logoBackgroundColor;
	}
	
	public String getPoNumber() {
		return poNumber;
	}
	
	public String getSku() {
		return sku;
	}
	
	public String getProduct() {
		return product;
	}
	
	public String getColor() {
		return color;
	}
	
	public String getDevice() {
		return device;
	}
	
	public String getFamily() {
		return family;
	}
	
	public String getDesign() {
		return design;
	}
	
	public Path getRawImagePath() {
		return rawImagePath;
	}
	
	public Path getReplicatedImagePath() {
		return replicatedImagePath;
	}
	
	public boolean hasLogo() {
		return withLogo;
	}
	
	public boolean isFloating() {
		return isFloating;
	}
	
	public boolean isCustomCase() {
		return isCustomCase;
	}
	
	public void setRawImagePath(Path path) {
		rawImagePath = path;
	}
	
	public void setReplicatedImagePath(Path path) {
		replicatedImagePath = path;
	}
	
	public String toString() {
		return "Product: " + getProduct() + System.lineSeparator()
			+ "Color: " + getColor() + System.lineSeparator();
	}
}
