package iren.entities;

public class SizingCategory {

	private int width;
	
	private int design;
	private int designNoLogo;
	
	private int designUpdated;
	private int designNoLogoUpdated;
	
	public SizingCategory(int w, int d, int dnl, int du, int dnlu) {
		
		width = w;
		design = d;
		designNoLogo = dnl;
		designUpdated = du;
		designNoLogoUpdated = dnlu;
	}
	
	public int getWidth() {
		return width;
	}

	public int getDesign() {
		return design;
	}

	public int getDesignNoLogo() {
		return designNoLogo;
	}
	
	public int getDesignUpdated() {
		return designUpdated;
	}
	
	public int getDesignNoLogoUpdated() {
		return designNoLogoUpdated;
	}
}
