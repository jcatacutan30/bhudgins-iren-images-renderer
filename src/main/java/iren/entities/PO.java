package iren.entities;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import hudgins.bobby.logging.JLog;

public class PO {
	
	public static int TYPE_PH_AMG = 1;
	public static int TYPE_UK_AMG = 2;
	public static int TYPE_FL_AMG = 3;
	public static int TYPE_PH = 4;
	public static int TYPE_UK = 5;
	public static int TYPE_FL = 6;
	
	private Sku Sku;
	private int Quantity;
	private String BuyerCountry;
	private Date PoDate;
	private String PoNumber;
	private String Srn;
	private String Son;
	
	public PO(String sku, int qty, String ctry, Date dte, String pon, String srn, String son) {
		
		Sku = new Sku(sku, pon);
		Quantity = qty;
		BuyerCountry = ctry;
		PoDate = dte;
		PoNumber = pon;
		Srn = srn;
		Son = son;
	}
	
	public Sku getSku() {
		return Sku;
	}

	public int getQuantity() {
		return Quantity;
	}

	public String getBuyerCountry() {
		return BuyerCountry;
	}

	public Date getPoDate() {
		return PoDate;
	}

	public String getPoNumber() {
		return PoNumber;
	}

	public String getSrn() {
		return Srn;
	}

	public String getSon() {
		return Son;
	}
	
	public static List<PO> getPos(List<String> poNumbers, int poType) throws SQLException {
				
		if (poType == 1 || poType == 2 || poType == 3)
			return getByAmalgamation(poNumbers, poType);
		else
			return getByPoNumber(poNumbers, poType);
	}
	
	private static List<PO> getByPoNumber(List<String> poNumbers, int poType) throws SQLException {

		String picker = "NOT IN ('UK', 'Florida')";
		if (poType == PO.TYPE_UK)
			picker = "= 'UK'";
		else if (poType == PO.TYPE_FL)
			picker = "= 'Florida'";
		
		String query = "SELECT" 
				+ " `otx`.`f_sage_order_no` AS `SageOrderNumber`," 
				+ " `POBySRN`.`ItemCode`AS `CustomLabel`,"
				+ " IFNULL(SUM(`otx`.`Quantity`), SUM(`POBySRN`.`LineQuantity`)) AS `Quantity`,"
				+ " `otx`.`Buyer_Country` AS `BuyerCountry`,"
				+ " `POBySRN`.`DateTimeCreated` AS `PoDate`,"
				+ " `POBySRN`.`PONumber`,"
				+ " `POBySRN`.`SalesRecordNumber`"
			+ " FROM `POBySRN`"
			+ " INNER JOIN `order_tracker_xls` AS `otx`"
				+ " ON `POBySRN`.`SalesRecordNumber` = `otx`.`Sales_Record_Number`"
			+ " WHERE"
				+ " `POBySRN`.`PONumber` IN (" + String.join(", ", poNumbers) + ")"
				+ " AND `POBySRN`.`PickerPH` " + picker
			+ " GROUP BY `otx`.`Buyer_Country`, `otx`.`Custom_Label`, `otx`.`Sales_Record_Number`"
			+ " ORDER BY SUBSTRING_INDEX(`POBySRN`.`ItemCode`, '-',-2);";

		List<PO> pos = new ArrayList<>();

		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);
		
		Database.close(con, rs);
		
		return pos;
	}
	
	private static List<PO> getByAmalgamation(List<String> poNumbers, int poType) throws SQLException {
		
		String picker = "NOT IN ('UK', 'Florida')";
		if (poType == PO.TYPE_UK_AMG)
			picker = "= 'UK'";
		else if (poType == PO.TYPE_FL_AMG)
			picker = "= 'Florida'";
		
		String query = "SELECT"
				+ " `otx`.`f_sage_order_no` AS `SageOrderNumber`,"
				+ " `amgline`.`f_CustomLabel` AS `CustomLabel`,"
				+ " `POBySRN`.`PONumber`,"
				+ " IFNULL(SUM(`POBySRN`.`LineQuantity`), SUM(`amgline`.`f_Quantity`)) AS `Quantity`,"
				+ " IFNULL(`otx`.`Buyer_Country`, 'United Kingdom') AS `BuyerCountry`,"
				+ " `amgpo`.`f_DateAdded` AS `PoDate`,"
				// + " `amgline`.`f_SageServer` AS `Site`,"
				+ " `POBySRN`.`SalesRecordNumber`"
				// + " `POBySRN`.`LineQuantity` AS `Qty`"
			+ " FROM t_amalgamated_po AS `amgpo`"
			+ " INNER JOIN t_amalgamated_po_line AS `amgline`"
				+ " ON `amgpo`.f_HptId = `amgline`.f_HptId"
			+ " LEFT JOIN `POBySRN`"
				+ " ON (`amgline`.`f_SageDocumentNumber` = `POBySRN`.`PONumber` AND `amgline`.`f_CustomLabel` = `POBySRN`.`ItemCode`)"
			+ " LEFT JOIN `order_tracker_xls` AS `otx`"
				+ " ON `POBySRN`.`SalesRecordNumber` = `otx`.`Sales_Record_Number`"
			+ " WHERE"
				+ " `amgpo`.`f_HptId` IN (" + String.join(", ", poNumbers) + ")"
				+ " AND `POBySRN`.`PickerPH` " + picker
			+ " GROUP BY `otx`.`Buyer_Country`, `amgline`.`f_CustomLabel`, `otx`.`f_sage_order_no`"
			+ " ORDER BY `amgline`.`f_CustomLabel`";

		List<PO> pos = new ArrayList<>();
			
		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);
		
		try {
			
			if (rs.next() == false)
				JLog.debug("No Result");
			else
				rs.previous();
			
			while (rs.next()) {
				pos.add(
					new PO(
						rs.getString("CustomLabel"), rs.getInt("Quantity"), rs.getString("BuyerCountry"),
						rs.getDate("PoDate"), rs.getString("PONumber"), rs.getString("SalesRecordNumber"),
						rs.getString("SageOrderNumber")
					)
				);
			}
			
		} catch (SQLException e) {
			
			Database.close(con, rs);
			JLog.error("Exception: " + e.getMessage());
			throw e;
		}
		
		Database.close(con, rs);
		return pos;
	}
}
