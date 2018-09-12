package iren.entities;

import java.sql.Connection;
import java.sql.ResultSet;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;

public class CustomCase {

	public static String getImagePath(String srn) throws Exception {
		
		String url = "";
		
		String query = "SELECT f_SRN, f_photo_url" 
                + " FROM t_srn_log" 
                + " WHERE  f_photo_url IS NOT NULL"
                + " AND f_Description LIKE 'Approved -%'"
                + " AND f_SRN = '" + srn + "' GROUP BY `f_srn`";

		Connection con  = Database.connect(BProp.get("db155_host"), BProp.get("db155_user"), BProp.get("db155_pass"));
		ResultSet rs = Database.query(con, query);
		
		if (!rs.next()) {
			Database.close(con, rs);
			throw new Exception ("Image for " + srn + " was not found");
		}
		
		rs.first();
		url = rs.getString("f_photo_url");
		Database.close(con, rs);
		
		return url;
	}
}
