package iren.entities;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;

public class CustomCase {

	public static String getImagePath(String srn) throws Exception {
		
		String url = "";
		
		String query = "SELECT f_SRN, f_photo_url" 
                + " FROM t_srn_log" 
                + " WHERE  f_photo_url IS NOT NULL"
                + " AND f_Description LIKE 'Approved -%'"
                + " AND f_SRN = '" + srn + "' GROUP BY `f_srn`";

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
