package iren.entities;

import hudgins.bobby.data.Sku;

public class DownloadItem {

	private Sku sku;
	private String srn;
	private int retries = 0;
	
	public DownloadItem(Sku sku, String srn) {
		this.sku = sku;
		this.srn = srn;
	}
	
	public Sku getSku() {
		return this.sku;
	}
	
	public void incrementRetries() {
		this.retries++;
	}
	
	public int getRetries() {
		return this.retries;
	}
	
	public String getSrn() {
		return this.srn;
	}
}
