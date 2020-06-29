package iren.entities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Sku;

public class Jig {

	private int index = 1;
	private String groupCode = "";
	private Boolean isCombi = false;
	private List<Sku> skus = new ArrayList<>();
	private Map<Integer, JigMeasure> measurement;
	
	private static Map<
		String, // GroupCode
		List<Jig>
	> jigs = new HashMap<>();
	
	public Jig(Map<Integer, JigMeasure> jms, String gc, boolean ic) {
		measurement = jms;
		groupCode = gc;
		isCombi = ic;
	}
	
	public boolean isFull() {
		
		int maxItems = 0;
		for (JigMeasure jms : measurement.values())
			maxItems += jms.getItemCount().x * jms.getItemCount().y;
		
		if (skus.size() < maxItems)
			return false;
		return true;
	}
	
	public void addSku(Sku sku) {
		skus.add(sku);
	}
	
	public List<Sku> getSkus() {
		return skus;
	}
	
	public Map<Integer, JigMeasure> getMeasurement() {
		return measurement;
	}
	
	public boolean isCombi() {
		return isCombi;
	}
	
	
	/* STATIC METHODS */
	
	public static Map<String, List<Jig>> getJigs() {
		return jigs;
	}

	public static void addPo(String mfg, PO po, boolean isCombi) throws Exception {
		
		JigDeviceMeasure jdm = JigDeviceMeasure.get(mfg, po.getSku().getProduct(), po.getSku().getDevice(), isCombi);
		
		String groupCode = (isCombi ? jdm.getGroupCode()
				: po.getSku().getDevice());
		
		String jigListKey = groupCode;
		if (BProp.getBoolean("splitPrimeEnabled") && po.isPrime())
			jigListKey = "PRIME_" + groupCode;
		
		Map<Integer, JigMeasure> jms = JigMeasure.get(mfg, po.getSku().getProduct(), groupCode);
		
		
		if (!jigs.containsKey(jigListKey))
			createJig(jigListKey, jms, isCombi);
		
		Jig jig = jigs.get(jigListKey)
				.get(jigs.get(jigListKey).size() - 1);
		
		for (int ctr = 0; ctr < po.getQuantity(); ctr++) {
			
			if (jig.isFull()) {
				createJig(jigListKey, jms, isCombi);
				jig = jigs.get(jigListKey).get(jigs.get(jigListKey).size() - 1);
			}
			
			jig.addSku(po.getSku());
		}
		
	}
	
	public static int getTotalJigs() {
		
		int jigCount = 0;
		
		for (Entry<String, List<Jig>> entry : jigs.entrySet())
			jigCount += entry.getValue().size();
		
		return jigCount;
	}
	
	public static void createJig(String groupCode, Map<Integer, JigMeasure> jms, boolean isCombi) {

		if (!jigs.containsKey(groupCode))
			jigs.put(groupCode, new ArrayList<>());
		jigs.get(groupCode).add(new Jig(jms, groupCode, isCombi));
	}

	public static void reset() {
		jigs = new HashMap<>();
	}

	public void setIndex(int i) {
		index = i;
	}
	
	public int getIndex() {
		return index;
	}
	
	public String getGroupCode() {
		return groupCode;
	}
}
