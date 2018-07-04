package iren.entities;

import java.util.ArrayList;
import java.util.List;

import hudgins.bobby.data.BProp;

public class Jig {

	private List<Sku> skus = new ArrayList<>();
	private int index = 0;
	
	private static List<Jig> jigs = new ArrayList<>();
	
	public Jig() {
		
	}
	
	public boolean isFull() {
		
		int maxItems = Integer.parseInt(BProp.get("jig_count_x")) * Integer.parseInt(BProp.get("jig_count_y"));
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
	
	
	/* STATIC METHODS */
	
	public static List<Jig> getJigs() {
		return jigs;
	}

	public static void addPo(PO po) {
		
		if (jigs.size() == 0)
			createJig();
		
		Jig jig = jigs.get(jigs.size() - 1);
		
		for (int ctr = 0; ctr < po.getQuantity(); ctr++) {
			
			if (jig.isFull()) {
				createJig();
				jig = jigs.get(jigs.size() - 1);
			}
			
			jig.addSku(po.getSku());
		}
	}
	
	public static void createJig() {
		jigs.add(new Jig());
	}

	public static void reset() {
		jigs = new ArrayList<>();
	}

	public void setIndex(int i) {
		index = i;
	}
	
	public int getIndex() {
		return index;
	}
}
