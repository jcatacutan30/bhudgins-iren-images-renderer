package iren.entities;

import JLog2.JLog;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;

public class CustomCase {

	public static String getImagePath(String srn) throws Exception {
		
		String url = "";
		
		String originalSrn = srn;
		if (srn.contains("PO"))
			originalSrn = originalSrn.replaceAll("PO[0-9]+", "");
		
		String query = "SELECT *"
				+ " FROM t_srn_log"
				+ " WHERE (f_SRN = '" + originalSrn + "'"
				+ " OR f_SRN LIKE '" + originalSrn + "PO%')"
				+ " AND f_Description LIKE 'Approved -%'"
				+ " AND f_photo_url IS NOT NULL"
				+ " ORDER BY DATE(f_date_added) DESC"
				+ " LIMIT 1";
		
		JLog.debug(query);

		DataQuery dq = new DataQuery(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		dq.query(query);
		
		if (!dq.next()) {
			dq.close();
			throw new Exception ("Image for " + srn + " was not found");
		}
		
		dq.first();
		url = dq.getString("f_photo_url");
		dq.close();
		
		return url;
	}
}
