package com.edu.uptc.persistenceworkshop.persistence;

import com.edu.uptc.persistenceworkshop.enums.ETypeFile;
import com.edu.uptc.persistenceworkshop.interfaces.IActionsFile;
import com.edu.uptc.persistenceworkshop.model.*;

import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class HandlingPersistence extends FilePlain implements IActionsFile {

    private List<Vehicle> listVehicle;
    private List<User> listUser;
    private List<VehicleRate> listVehicleRate;
    private List<RecordParking> listRecordParking;
    private int limit;

    private final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public HandlingPersistence() {
        super();
      
        this.limit = super.getLimit();
        this.listVehicle = new ArrayList<>();
        this.listUser = new ArrayList<>();
        this.listVehicleRate = new ArrayList<>();
        this.listRecordParking = new ArrayList<>();

        
        String userFilePath = config.getPathFiles().concat("users.ser");
        if (!new File(userFilePath).exists()) {
            addSampleUsers();
            dumpFile(ETypeFile.SERIALIZED);
        }
        loadFile(ETypeFile.SERIALIZED);

        
        String rateCsvPath = config.getPathFiles().concat("vehicle_rates.csv");
        if (!new File(rateCsvPath).exists()) {
            addSampleVehicleRates();
            dumpFile(ETypeFile.CSV);
        }
        loadFile(ETypeFile.CSV);

        
        String vehicleXmlPath = config.getPathFiles().concat("vehicles.xml");
        if (new File(vehicleXmlPath).exists()) {
            loadVehiclesFromXML();
        }

        
        String recordPath = config.getPathFiles().concat("recordParking.json");
        File recordFile = new File(recordPath);
        if (!recordFile.exists()) {
            dumpRecordParking(); 
        } else {
            loadRecordParking();
        }
    }

    public String addListRecordParking(String licensePlate, LocalDateTime entry, LocalDateTime departure) {
    try {
        if (entry == null || departure == null) {
            return "Invalid dates.";
        }

        Vehicle vehicle = findVehicleByLicensePlate(licensePlate);
        if (vehicle == null) return "Vehicle with plate " + licensePlate + " not found.";

        if (!departure.isAfter(entry)) {
            return "The departure date must be after the entry date.";
        }

        if (!validateCapacityInRange(entry, departure)) {
            return "Cannot add the record: the parking lot capacity limit was reached during at least one hour of the range.";
        }

        for (RecordParking r : listRecordParking) {
            if (r.getLicensePlate().equalsIgnoreCase(licensePlate)) {
                LocalDateTime rEntry = r.getEntryTime();
                LocalDateTime rDeparture = r.getDepartureTime();
                if (rEntry == null || rDeparture == null) continue;

                boolean overlap = !(departure.isBefore(rEntry) || entry.isAfter(rDeparture));
                if (overlap) {
                    return "Cannot add: the dates overlap with another record of this vehicle ("
                            + r.getEntryTimeFormatted() + " - " + r.getDepartureTimeFormatted() + ").";
                }
            }
        }

        long hours = ChronoUnit.HOURS.between(entry, departure);
        if (hours <= 0) hours = 1;
        double total = vehicle.getPricePerHour() * hours;

        RecordParking record = new RecordParking(licensePlate, entry, departure, total);
        listRecordParking.add(record);

        dumpRecordParking();

        return "Record added successfully: " + record.toString();

    } catch (Exception e) {
        return "Error adding the record: " + e.getMessage();
    }
}

public String showAllRecordParking() {
    if (listRecordParking.isEmpty()) return "No parking records available.";

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    StringBuilder sb = new StringBuilder("===== LIST OF PARKING RECORDS =====\n");
    for (RecordParking r : listRecordParking) {
        String entryStr = r.getEntryTime() != null ? r.getEntryTime().format(formatter) : "N/A";
        String departureStr = r.getDepartureTime() != null ? r.getDepartureTime().format(formatter) : "N/A";

        sb.append("Plate: ").append(r.getLicensePlate())
          .append(", Entry: ").append(entryStr)
          .append(", Exit: ").append(departureStr)
          .append(", Total: $").append(r.getTotal())
          .append("\n");
    }
    sb.append("===================================\n");
    return sb.toString();
}

public String deleteRecordParking(String licensePlate) {
    int count = 0;
    Iterator<RecordParking> iterator = listRecordParking.iterator();

    while (iterator.hasNext()) {
        RecordParking r = iterator.next();
        if (r.getLicensePlate().equalsIgnoreCase(licensePlate)) {
            iterator.remove();
            count++;
        }
    }
    if (count > 0) {
        dumpRecordParking();
        return "Deleted " + count + " records with plate " + licensePlate + ".";
    } else {
        return "No records found with plate " + licensePlate + ".";
    }
}

public String deleteRecordParking(String licensePlate, String entryDateTime, String departureDateTime) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    LocalDateTime entry;
    LocalDateTime departure;

    try {
        entry = LocalDateTime.parse(entryDateTime, formatter);
        departure = LocalDateTime.parse(departureDateTime, formatter);
    } catch (Exception e) {
        return "Invalid date/time format. Use dd/MM/yyyy HH:mm";
    }

    Iterator<RecordParking> iterator = listRecordParking.iterator();
    while (iterator.hasNext()) {
        RecordParking r = iterator.next();

        if (r.getLicensePlate().equalsIgnoreCase(licensePlate) &&
            r.getEntryTime().equals(entry) &&
            r.getDepartureTime().equals(departure)) {

            iterator.remove();
            dumpRecordParking();
            return "Record deleted successfully: " + r.toString();
        }
    }

    return "No record found that exactly matches the plate and specified dates.";
}

public String updateRecordParking(String licensePlate, LocalDateTime oldEntry, LocalDateTime oldDeparture,
                                  LocalDateTime newEntry, LocalDateTime newDeparture) {
    try {
        if (newDeparture.isBefore(newEntry)) {
            return "The exit date/time cannot be earlier than the entry date/time.";
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        boolean conflict = validateUpdateConflict(licensePlate, oldEntry, oldDeparture, newEntry, newDeparture);
        if (conflict) {
            return "Cannot update the record: there is a capacity conflict or overlap.";
        }
        String oldEntryStr = oldEntry.format(formatter);
        String oldDepartureStr = oldDeparture.format(formatter);

        String removed = deleteRecordParking(licensePlate, oldEntryStr, oldDepartureStr);
        if (removed.equals("No record found that exactly matches the plate and specified dates.")) {
            return "Not deleted.";
        }

        String addResult = addListRecordParking(licensePlate, newEntry, newDeparture);

        if (addResult.startsWith("Record added successfully")) {
            return "Record updated successfully.";
        } else {
            return "Error adding the new record after deleting the previous one: " + addResult;
        }

    } catch (Exception e) {
        return "Error updating the record: " + e.getMessage();
    }
}

public boolean validateUpdateConflict(String licensePlate, LocalDateTime oldEntry, LocalDateTime oldDeparture,
                                      LocalDateTime newEntry, LocalDateTime newDeparture) {

    List<RecordParking> tempList = new ArrayList<>(listRecordParking);

    tempList.removeIf(r ->
            r.getLicensePlate().equalsIgnoreCase(licensePlate) &&
            r.getEntryTime().equals(oldEntry) &&
            r.getDepartureTime().equals(oldDeparture)
    );

    LocalDateTime current = newEntry;
    while (!current.isAfter(newDeparture)) {
        int count = 0;

        for (RecordParking r : tempList) {
            LocalDateTime rEntry = r.getEntryTime();
            LocalDateTime rDeparture = r.getDepartureTime();

            boolean overlap = !(newDeparture.isBefore(rEntry) || newEntry.isAfter(rDeparture));
            if (r.getLicensePlate().equalsIgnoreCase(licensePlate) && overlap) {
                return true;
            }

            if (!current.isBefore(rEntry) && !current.isAfter(rDeparture)) {
                count++;
            }
        }

        if (count >= limit) {
            return true;
        }

        current = current.plusHours(1);
    }

    return false;
}


public List<RecordParking> findRecordsByPlate(String licensePlate) {
    if (licensePlate == null || licensePlate.trim().isEmpty()) return null;

    List<RecordParking> result = new ArrayList<>();
    for (RecordParking r : listRecordParking) {
        if (r.getLicensePlate().equalsIgnoreCase(licensePlate.trim())) {
            result.add(r);
        }
    }

    return result.isEmpty() ? null : result;
}

public boolean validateCapacityInRange(LocalDateTime start, LocalDateTime end) {
    if (start == null || end == null || start.isAfter(end)) {
        throw new IllegalArgumentException("Invalid dates.");
    }

    LocalDateTime current = start;

    while (!current.isAfter(end)) {
        int count = 0;

        for (RecordParking r : listRecordParking) {
            LocalDateTime entry = r.getEntryTime();
            LocalDateTime departure = r.getDepartureTime();

            if (!current.isBefore(entry) && !current.isAfter(departure)) {
                count++;
            }
        }

        if (count >= limit) {
            return false;
        }

        current = current.plusHours(1);
    }

    return true;
}

public LocalDateTime validateDate(int day, int month, int year, int hour) {
    try {
        if (year < 1900 || year > 2100) return null;
        if (month < 1 || month > 12) return null;

        LocalDate.of(year, month, day);

        if (hour < 0 || hour > 23) return null;

        return LocalDateTime.of(year, month, day, hour, 0);

    } catch (Exception e) {
        return null;
    }
}

public double totalRevenueByDate(LocalDate targetDate) {
    double totalRevenue = 0.0;

    for (RecordParking r : listRecordParking) {
        LocalDate entryDate = r.getEntryTime().toLocalDate();
        LocalDate exitDate = r.getDepartureTime().toLocalDate();

        if (!targetDate.isBefore(entryDate) && !targetDate.isAfter(exitDate)) {
            totalRevenue += r.getTotal();
        }
    }

    return totalRevenue;
}

public void dumpRecordParking() {
    String path = config.getPathFiles() + "recordParking.json";
    File file = new File(path);
    file.getParentFile().mkdirs();

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
        writer.write("[\n");
        for (int i = 0; i < listRecordParking.size(); i++) {
            RecordParking r = listRecordParking.get(i);
            String entryStr = r.getEntryTime() != null ? r.getEntryTime().format(FORMATTER) : "";
            String departureStr = r.getDepartureTime() != null ? r.getDepartureTime().format(FORMATTER) : "";

            writer.write("  {\n");
            writer.write("    \"licensePlate\": \"" + r.getLicensePlate() + "\",\n");
            writer.write("    \"entryTime\": \"" + entryStr + "\",\n");
            writer.write("    \"departureTime\": \"" + departureStr + "\",\n");
            writer.write("    \"total\": " + r.getTotal() + "\n");
            writer.write("  }" + (i < listRecordParking.size() - 1 ? "," : "") + "\n");
        }
        writer.write("]");
    } catch (IOException e) {
        e.printStackTrace();
    }
}

public void loadRecordParking() {
    listRecordParking.clear();
    String path = config.getPathFiles() + "recordParking.json";
    File file = new File(path);
    if (!file.exists()) return;

    try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
        StringBuilder json = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            json.append(line.trim());
        }

        String jsonString = json.toString();
        if (jsonString.length() <= 2) return;

        jsonString = jsonString.substring(1, jsonString.length() - 1).trim();
        String[] objects = jsonString.split("\\},\\{");

        for (String obj : objects) {
            obj = obj.replace("{", "").replace("}", "").trim();
            String[] fields = obj.split(",");
            String licensePlate = "", entryTimeStr = "", departureTimeStr = "";
            double total = 0.0;

            for (String field : fields) {
                String[] keyValue = field.split(":", 2);
                if (keyValue.length < 2) continue;
                String key = keyValue[0].replace("\"", "").trim();
                String value = keyValue[1].replace("\"", "").trim();

                switch (key) {
                    case "licensePlate": licensePlate = value; break;
                    case "entryTime": entryTimeStr = value; break;
                    case "departureTime": departureTimeStr = value; break;
                    case "total": total = Double.parseDouble(value); break;
                }
            }

            try {
                LocalDateTime entryTime = entryTimeStr.isEmpty() ? null : LocalDateTime.parse(entryTimeStr, FORMATTER);
                LocalDateTime departureTime = departureTimeStr.isEmpty() ? null : LocalDateTime.parse(departureTimeStr, FORMATTER);

                listRecordParking.add(new RecordParking(licensePlate, entryTime, departureTime, total));
            } catch (Exception e) {
                System.out.println("Record ignored: error parsing dates for plate " + licensePlate);
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}

public String addVehicle(String licensePlate, String typeVehicle, String owner, String model, String color) {
    if (licensePlate == null || licensePlate.trim().isEmpty())
        return "The plate cannot be empty.";

    if (findVehicleByLicensePlate(licensePlate) != null)
        return "A vehicle with plate " + licensePlate + " already exists.";

    if (typeVehicle == null || typeVehicle.trim().isEmpty())
        return "The vehicle type cannot be empty.";

    String inputNorm = java.text.Normalizer
            .normalize(typeVehicle.trim(), java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
            .toUpperCase(Locale.ROOT);

    double price = 0;
    boolean typeFound = false;

    if (listVehicleRate == null || listVehicleRate.isEmpty()) {
        return "No rates loaded. Vehicle could not be registered.";
    }

    for (VehicleRate rate : listVehicleRate) {
        if (rate == null || rate.getTypeVehicle() == null) continue;

        String rateNorm = java.text.Normalizer
                .normalize(rate.getTypeVehicle().trim(), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toUpperCase(Locale.ROOT);

        if (rateNorm.equals(inputNorm)) {
            price = rate.getPrice();
            typeFound = true;
            break;
        }
    }

    if (!typeFound) {
        StringBuilder allowed = new StringBuilder();
        for (int i = 0; i < listVehicleRate.size(); i++) {
            if (listVehicleRate.get(i) != null && listVehicleRate.get(i).getTypeVehicle() != null) {
                if (allowed.length() > 0) allowed.append(", ");
                allowed.append(listVehicleRate.get(i).getTypeVehicle().trim());
            }
        }
        return "Invalid vehicle type. Valid types: " + allowed.toString();
    }

    String plateClean = licensePlate.trim();
    String typeClean = typeVehicle.trim().toUpperCase(Locale.ROOT);
    String ownerClean = owner == null ? "" : owner.trim();
    String modelClean = model == null ? "" : model.trim();
    String colorClean = color == null ? "" : color.trim();

    Vehicle vehicle = new Vehicle(plateClean, typeClean, ownerClean, modelClean, colorClean, price);
    listVehicle.add(vehicle);
    dumpVehiclesToXML();

    return "Vehicle successfully registered with rate: $" + price;
}

public String deleteVehicle(String licensePlate) {
    Iterator<Vehicle> iterator = listVehicle.iterator();
    while (iterator.hasNext()) {
        Vehicle vehicle = iterator.next();
        if (vehicle.getLicensePlate().equalsIgnoreCase(licensePlate)) {
            iterator.remove();

            deleteRecordsByLicensePlate(licensePlate);
            dumpVehiclesToXML();
            dumpRecordParking();
            return "Vehicle and its parking records successfully deleted.";
        }
    }
    return "No vehicle found with that plate.";
}

private void deleteRecordsByLicensePlate(String licensePlate) {
    Iterator<RecordParking> iterator = listRecordParking.iterator();
    while (iterator.hasNext()) {
        RecordParking record = iterator.next();
        if (record.getLicensePlate().equalsIgnoreCase(licensePlate)) {
            iterator.remove();
        }
    }
}

 

    public String showAllVehicles() {
    if (listVehicle.isEmpty()) return "No vehicles registered.\n";

    StringBuilder sb = new StringBuilder("===== VEHICLE LIST =====\n");
    for (Vehicle v : listVehicle) {
        sb.append("Plate: ").append(v.getLicensePlate())
          .append(", Type: ").append(v.getTypeVehicle())
          .append(", Owner: ").append(v.getOwner())
          .append(", Model: ").append(v.getModel())
          .append(", Color: ").append(v.getColor())
          .append(", Price/Hour: $").append(v.getPricePerHour())
          .append("\n");
    }
    sb.append("=========================\n");
    return sb.toString();
}

public boolean updateVehicleByPlate(String licensePlate, String newType, String newOwner, String newModel, String newColor) {
    Vehicle vehicle = findVehicleByLicensePlate(licensePlate);
    if (vehicle == null) {
        System.out.println("No vehicle found with plate: " + licensePlate);
        return false;
    }

    double newPrice = 0;
    for (VehicleRate rate : listVehicleRate) {
        if (rate.getTypeVehicle().equalsIgnoreCase(newType)) {
            newPrice = rate.getPrice();
            break;
        }
    }

    vehicle.setTypeVehicle(newType);
    vehicle.setOwner(newOwner);
    vehicle.setModel(newModel);
    vehicle.setColor(newColor);
    vehicle.setPricePerHour(newPrice);
    dumpVehiclesToXML();
    System.out.println("Vehicle updated successfully.");
    return true;
}

public boolean isValidVehicleType(String typeVehicle) {
    if (typeVehicle == null) return false; 

    String upperType = typeVehicle.trim().toUpperCase();

    return upperType.equals("CAR") || upperType.equals("MOTORCYCLE") || upperType.equals("BICYCLE");
}

public Vehicle findVehicleByLicensePlate(String licensePlate) {
    for (Vehicle vehicle : listVehicle) {
        if (vehicle.getLicensePlate().equalsIgnoreCase(licensePlate)) return vehicle;
    }
    return null;
}

public int countVehiclesByDate(LocalDate targetDate) {
    Set<String> uniquePlates = new HashSet<>();

    for (RecordParking r : listRecordParking) {
        LocalDateTime entry = r.getEntryTime();
        LocalDateTime departure = r.getDepartureTime();

        if (entry != null && departure != null) {
            LocalDate entryDate = entry.toLocalDate();
            LocalDate departureDate = departure.toLocalDate();

            if ((targetDate.isEqual(entryDate) || targetDate.isAfter(entryDate)) &&
                (targetDate.isEqual(departureDate) || targetDate.isBefore(departureDate))) {
                uniquePlates.add(r.getLicensePlate());
            }
        }
    }

    return uniquePlates.size();
}

private void dumpVehiclesToXML() {
    try (XMLEncoder encoder = new XMLEncoder(new BufferedOutputStream(new FileOutputStream(config.getPathFiles() + "vehicles.xml")))) {
        encoder.writeObject(listVehicle);
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void loadVehiclesFromXML() {
    try (XMLDecoder decoder = new XMLDecoder(
            new BufferedInputStream(new FileInputStream(config.getPathFiles() + "vehicles.xml")))) {

        Object obj = decoder.readObject();
        if (obj instanceof List<?>) {
            List<?> tempList = (List<?>) obj;
            List<Vehicle> vehicles = new ArrayList<>();
            for (Object o : tempList) {
                if (o instanceof Vehicle) {
                    vehicles.add((Vehicle) o);
                }
            }
            this.listVehicle = vehicles;
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void addUser(User user) {
    if (findUserByName(user.getUserName()) == null) listUser.add(user);
}

private User findUserByName(String username) {
    for (User user : listUser) {
        if (user.getUserName().equals(username)) return user;
    }
    return null;
}

public void addSampleUsers() {
    addUser(new User("admin", "admin123"));
    addUser(new User("admin2", "Pass123"));
}

public boolean validateUserCredentials(String username, String password) {
    for (User user : listUser) {
        if (user.getUserName().equals(username) && user.getPassword().equals(password)) {
            return true; 
        }
    }
    return false;
}

private void dumpUsersToSerializedFile() {
    try (FileOutputStream fileOut = new FileOutputStream(config.getPathFiles() + "users.ser");
         ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
        out.writeObject(this.listUser);
    } catch (Exception e) {
        e.printStackTrace();
    }
}

@SuppressWarnings("unchecked")
private void loadUsersFromSerializedFile() {
    try (FileInputStream fileIn = new FileInputStream(config.getPathFiles() + "users.ser");
         ObjectInputStream in = new ObjectInputStream(fileIn)) {
        this.listUser = (List<User>) in.readObject();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

public void addSampleVehicleRates() {
    listVehicleRate.add(new VehicleRate("CAR", 4000));
    listVehicleRate.add(new VehicleRate("MOTORCYCLE", 2000));
    listVehicleRate.add(new VehicleRate("BICYCLE", 1000));
}

private void dumpVehicleRatesToCSV() {
    String path = config.getPathFiles() + "vehicle_rates.csv";
    List<String> content = new ArrayList<>();
    for (VehicleRate rate : listVehicleRate) content.add(rate.getTypeVehicle() + "," + rate.getPrice());
    writer(path, content);
}

private void loadVehicleRatesFromCSV() {
    String path = config.getPathFiles() + "vehicle_rates.csv";
    List<String> lines = reader(path);
    for (String line : lines) {
        StringTokenizer tokenizer = new StringTokenizer(line, ",");
        if (tokenizer.countTokens() == 2) {
            String type = tokenizer.nextToken().trim();
            double price = Double.parseDouble(tokenizer.nextToken().trim());
            listVehicleRate.add(new VehicleRate(type, price));
        }
    }
}

@Override
public void loadFile(ETypeFile eTypeFile) {
    if (eTypeFile.equals(ETypeFile.SERIALIZED)) loadUsersFromSerializedFile();
    else if (eTypeFile.equals(ETypeFile.CSV)) loadVehicleRatesFromCSV();
}

@Override
public void dumpFile(ETypeFile eTypeFile) {
    if (eTypeFile.equals(ETypeFile.SERIALIZED)) dumpUsersToSerializedFile();
    else if (eTypeFile.equals(ETypeFile.CSV)) dumpVehicleRatesToCSV();
}

public List<User> getListUser() { return listUser; }
public void setListUser(List<User> listUser) { this.listUser = listUser; }
public List<VehicleRate> getListVehicleRate() { return listVehicleRate; }
public void setListVehicleRate(List<VehicleRate> listVehicleRate) { this.listVehicleRate = listVehicleRate; }
}
