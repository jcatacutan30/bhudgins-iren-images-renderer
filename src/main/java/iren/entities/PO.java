package iren.entities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.data.Sku;
import hudgins.bobby.process.BProgressMonitor;
import JLog2.JLog;

public class PO {
	
	private Sku Sku;
	private int Quantity;
	private String BuyerCountry;
	private Date PoDate;
	private String PoNumber;
	private String Srn;
	private String Son;
	private Boolean IsPrime;
	
	public static final int SAGE_SERVER_PH = 0;
	public static final int SAGE_SERVER_UK = 1;
	public static final int SAGE_SERVER_FL = 2;
	
	public static final int PICKER_PH = 3;
	public static final int PICKER_UK = 4;
	public static final int PICKER_FL = 5;
	public static final int PICKER_DE = 6;
	
	public PO(String sku, int qty, String ctry, Date dte, String pon, String srn, String son, Boolean ip) throws Exception {
		this(sku, qty, ctry, dte, pon, srn, son, ip, null);
	}
	
	public PO(String sku, int qty, String ctry, Date dte, String pon, String srn, String son, Boolean ip, DataQuery dq) throws Exception {
		
		Sku = new Sku(sku, pon, dq);
		Quantity = qty;
		BuyerCountry = ctry;
		PoDate = dte;
		PoNumber = pon;
		Srn = srn;
		Son = son;
		IsPrime = ip;
	}
	
	public boolean isDrecoReplicated() {
		
		if (!Sku.getProduct().equalsIgnoreCase("LB")
				|| Sku.isCustomCase() || !Sku.isDrecoReady())
			return false;
		return true;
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
	
	public Boolean isPrime() {
		return IsPrime;
	}
	
	public static List<PO> getPos(List<String> tempPoNums, int unusedVariable_SageServer,
			BProgressMonitor bpm) throws Exception {

		List<PO> pos = new ArrayList<>();
		List<String> poNumbers = new LinkedList<>(tempPoNums);
		
		/**
		 * Check for sku inputs
		 */
		
		Collection<String> skuInputs = new ArrayList<>();
		Pattern r = Pattern.compile("(.+\\-.+\\-.+\\-.+)");
		
		for (String input : poNumbers) {
			Matcher m = r.matcher(input);
			if (m.find()) {
				skuInputs.add(input);
				JLog.debug("SKU: " + input);
			}
		}
		
		/**
		 * Remove sku inputs from po query
		 */
		;
		poNumbers.removeAll(skuInputs);
		
		if (poNumbers.size() > 0) {
			String query = "SELECT"
					+ " `otx`.`f_sage_order_no` AS `SageOrderNumber`,"
					+ " `amgline`.`f_CustomLabel` AS `CustomLabel`,"
					+ " `POBySRN`.`PONumber`,"
					+ " IFNULL(SUM(`POBySRN`.`LineQuantity`), SUM(`amgline`.`f_Quantity`)) AS `Quantity`,"
					+ " IFNULL(`otx`.`Buyer_Country`, 'United Kingdom') AS `BuyerCountry`,"
					+ " `amgpo`.`f_DateAdded` AS `PoDate`,"
					+ " `POBySRN`.`SalesRecordNumber`,"
					+ " (select f_is_prime from t_marketplace_prime_orders a inner join t_ebay_transaction b on a.f_sales_record_number = b.f_sales_record_number inner join t_accessory c on b.f_sales_record_number = c.f_sales_record_number where c.f_accessory_srn = `otx`.`Sales_Record_Number`) AS `IsPrime`"
				+ " FROM t_amalgamated_po AS `amgpo`"
				+ " INNER JOIN t_amalgamated_po_line AS `amgline`"
					+ " ON `amgpo`.f_HptId = `amgline`.f_HptId"
				+ " LEFT JOIN `POBySRN`"
					+ " ON (`amgline`.`f_SageDocumentNumber` = `POBySRN`.`PONumber` AND `amgline`.`f_CustomLabel` = `POBySRN`.`ItemCode`)"
				+ " LEFT JOIN `order_tracker_xls` AS `otx`"
					+ " ON `POBySRN`.`SalesRecordNumber` = `otx`.`Sales_Record_Number`"
				+ " WHERE"
					+ " `amgpo`.`f_HptId` IN (" + String.join(", ", poNumbers) + ")"
				+ " GROUP BY `otx`.`Buyer_Country`, `amgline`.`f_CustomLabel`, `POBySRN`.`SalesRecordNumber`"
				+ " ORDER BY `amgline`.`f_CustomLabel`, `otx`.`Buyer_Country`";
	
			DataQuery dq = new DataQuery(BProp.get("dbrds_host"),
				BProp.get("db155_user"), BProp.get("dbrds_pass"));
		
			dq.query(query);
			JLog.debug(query);
			
			if (dq.next() == false)
				JLog.debug("No Result");
			else
				dq.previous();
			
			
			while (dq.next()) {
				
				PO po = new PO(
					dq.getString("CustomLabel"), dq.getInt("Quantity"), dq.getString("BuyerCountry"),
					dq.getDate("PoDate"), dq.getString("PONumber"), dq.getString("SalesRecordNumber"),
					dq.getString("SageOrderNumber"), dq.getBoolean("IsPrime"));
				
				pos.add(po);
			}
			
			dq.close();
		}
			
		/**
		 * Create dummy pos for sku inputs
		 */
		
		String dummy_buyerCountry = "United Kingdom";
		Date dummy_poDate = new Date();
		
		for (String sku : skuInputs) {
			
			PO po = new PO(sku, 1, dummy_buyerCountry,
					dummy_poDate, "08281990", "08281990", "08281990", false);
			
			pos.add(po);
		}
		
		bpm.setTotalProgress(pos.size());
		
		for (PO po : pos) {
			po.getSku().completeDetails(new DataQuery(BProp.get("db155_host"),
					BProp.get("db155_user"), BProp.get("db155_pass")));
			bpm.incrementProgress();
		}
		
		return pos;
	}

	public static String pickerToCountryCode(int picker) {
		
		String mf = "PH";
		if (picker == PO.PICKER_UK)
			mf = "UK";
		else if (picker == PO.PICKER_FL)
			mf = "FL";
		else if (picker == PO.PICKER_DE)
			mf = "DE";
		
		return mf;
	}

	public static int sageServerFromString(String ccode) {

		if (ccode.equals("UK"))
			return SAGE_SERVER_UK;
		else if (ccode.equals("FL"))
			return SAGE_SERVER_FL;
		else
			return SAGE_SERVER_PH;
	}

	public static int pickerFromString(String ccode) {

		if (ccode.equals("UK"))
			return PICKER_UK;
		else if (ccode.equals("FL"))
			return PICKER_FL;
		else if (ccode.equals("DE"))
			return PICKER_DE;
		else
			return PICKER_PH;
	}
}
