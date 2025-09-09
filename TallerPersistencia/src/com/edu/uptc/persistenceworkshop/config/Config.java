package com.edu.uptc.persistenceworkshop.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.Properties;

public class Config {
	
	private static Config config;
	
	private String pathFiles;
	private String nameFileCSV;
	private String nameFileJson;
	private String nameFileXML;
	private String nameFileSer;
	private int maxVehicles;
	
	private Properties properties;
	
	private Config() {
		this.properties = new Properties();
		try (FileInputStream entrada = new FileInputStream("resources/config/appconfig.properties")) {
			properties.load(entrada);
			this.pathFiles = properties.getProperty("app.config.path.files");
			this.nameFileCSV = properties.getProperty("app.config.path.file.name.csv");
			this.nameFileJson = properties.getProperty("app.config.path.file.name.json");
			this.nameFileXML = properties.getProperty("app.config.path.file.name.xml");
			this.nameFileSer = properties.getProperty("app.config.path.file.name.serialized");
			String limit = properties.getProperty("app.config.max.vehicles");
	        this.maxVehicles = Integer.parseInt(limit);
	            
		} catch (IOException ex) {
			System.err.println("");
		}
	}
	
	public static Config getInstance() {
		if (Objects.isNull(config)) {
			config = new Config();
		}
		return config;
	}
	
	
	

	public void setPathFiles(String pathFiles) {
		this.pathFiles = pathFiles;
	}

	
	

	public void setNameFileCSV(String nameFileCSV) {
		this.nameFileCSV = nameFileCSV;
	}

	

	public void setNameFileJson(String nameFileJson) {
		this.nameFileJson = nameFileJson;
	}

	
	public void setNameFileXML(String nameFileXML) {
		this.nameFileXML = nameFileXML;
	}

	
	

	public void setNameFileSer(String nameFileSer) {
		this.nameFileSer = nameFileSer;
	}

	

	public void setMaxVehicles(int maxVehicles) {
		this.maxVehicles = maxVehicles;
	}
	
	


// ...existing code...
public String getPathFiles() {
    return pathFiles != null ? pathFiles : "resources/data/";
}

public String getNameFileCSV() {
    return nameFileCSV != null ? nameFileCSV : "VehicleRate.csv";
}

public String getNameFileJson() {
    return nameFileJson != null ? nameFileJson : "RecordParking.json";
}

public String getNameFileXML() {
    return nameFileXML != null ? nameFileXML : "Vehicle.xml";
}

public String getNameFileSer() {
    return nameFileSer != null ? nameFileSer : "User.ser";
}

public int getMaxVehicles() {
    return maxVehicles > 0 ? maxVehicles : 10;
}
}

// ...existing code...
