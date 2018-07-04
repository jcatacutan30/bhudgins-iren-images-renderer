package iren.entities;

import java.awt.Color;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import hudgins.bobby.logging.JLog;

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
	
	private UnitMeasurement unitMeasure;
	

	public Sku (String s) {
		
		sms = s.split("-");
		
		sku = s;
		setProductColor();
		device = sms[1];
		family = sms[2];
		design = sms[3];
		
		try {

			unitMeasure = UnitMeasurement.get(product + "-" + device);
			getDetails();
			
		} catch (Exception e) {
			
			JLog.error("SKU Details Fetch Error: " + e.getMessage());
			System.exit(0);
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
				+ " `ForegroundColor`, `BackgroundColor`"
			+ " FROM `headcase`.`tblDesigns`"
			+ " LEFT JOIN `replication`.`design_logo_colors`"
				+ " USING (`DesignID`)"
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

		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);

		rs.next();
		withLogo = rs.getBoolean("WithLogo");
		isFloating = rs.getBoolean("IsFloating");

		String fHex = rs.getString("ForegroundColor");
		if (!rs.wasNull())
			logoForegroundColor = Color.decode("#" + fHex.replace("#", "").toUpperCase());

		String bHex = rs.getString("BackgroundColor");
		if (!rs.wasNull())
			logoBackgroundColor = Color.decode("#" + bHex.replace("#", "").toUpperCase());
		if (isFloating)
			logoBackgroundColor = new Color(0, 0, 0, 0);

		Database.close(con, rs);
	}
	
	public int getWidthCategory() {
		return getUnitMeasurement().getSizeCategory().getWidth();
	}
	
	public Color getLogoForegroundColor() {
		return logoForegroundColor;
	}
	
	public Color getLogoBackgroundColor() {
		return logoBackgroundColor;
	}
	
	public int getDesignCategoryUpdated() {

		SizingCategory sc = getUnitMeasurement().getSizeCategory();
		
		if (withLogo)
			return sc.getDesignUpdated();
		return sc.getDesignNoLogoUpdated();
	}
	
	public int getDesignCategory() {
		
		SizingCategory sc = getUnitMeasurement().getSizeCategory();
		
		if (withLogo)
			return sc.getDesign();
		return sc.getDesignNoLogo();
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
	
	public UnitMeasurement getUnitMeasurement() {
		return unitMeasure;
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
