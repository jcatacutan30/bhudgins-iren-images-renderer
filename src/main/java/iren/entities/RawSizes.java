package iren.entities;

import hudgins.bobby.data.Sku;

public class RawSizes {

	private int width;
	
	private int design;
	private int designNoLogo;
	
	private int designUpdated;
	private int designNoLogoUpdated;
	
	public RawSizes(int w, int d, int dnl, int du, int dnlu) {
		
		width = w;
		design = d;
		designNoLogo = dnl;
		designUpdated = du;
		designNoLogoUpdated = dnlu;
	}
	
	public int getWidthCategory() {
		return width;
	}

	public int getDesignCategory(Sku sku) {
		
		if (sku.hasLogo())
			return design;
		return designNoLogo;
	}
	
	public int getDesignCategoryUpdated(Sku sku) {
		
		if (sku.hasLogo())
			return designUpdated;
		return designNoLogoUpdated;
	}

	/*
	public int getDesignNoLogo() {
		return designNoLogo;
	}
	
	public int getDesignNoLogoUpdated() {
		return designNoLogoUpdated;
	}
	*/
}
