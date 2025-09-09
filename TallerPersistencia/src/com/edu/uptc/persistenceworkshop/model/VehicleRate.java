package com.edu.uptc.persistenceworkshop.model;



public class VehicleRate {
    private String typeVehicle;
    private double price;

    public VehicleRate(String typeVehicle, double price) {
        this.typeVehicle = typeVehicle;
        this.price = price;
    }

	public String getTypeVehicle() {
		return typeVehicle;
	}

	public void setTypeVehicle(String typeVehicle) {
		this.typeVehicle = typeVehicle;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}
                
        
    
}
