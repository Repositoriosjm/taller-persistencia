package com.edu.uptc.persistenceworkshop.main;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

import com.edu.uptc.persistenceworkshop.model.RecordParking;
import com.edu.uptc.persistenceworkshop.persistence.HandlingPersistence;

public class Main {
    public static void main(String[] args) {
        HandlingPersistence persistence = new HandlingPersistence();
        Scanner scanner = new Scanner(System.in);

        boolean loggedIn = false;

        while (!loggedIn) {
            String username = JOptionPane.showInputDialog(null, "Enter username:", "Login", JOptionPane.QUESTION_MESSAGE);
            if (username == null) break;

            JPasswordField opt = new JPasswordField();
            int option = JOptionPane.showConfirmDialog(null, opt, "Enter password:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (option != JOptionPane.OK_OPTION) break;

            String password = new String(opt.getPassword());

            if (persistence.validateUserCredentials(username.trim(), password.trim())) {
                JOptionPane.showMessageDialog(null, "Access granted.");
                loggedIn = true;
            } else {
                JOptionPane.showMessageDialog(null, "Incorrect username or password. Try again.");
            }
        }

        int option = 0;
        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Register vehicle in system");
            System.out.println("2. View all vehicles");
            System.out.println("3. Update a vehicle");
            System.out.println("4. Delete a vehicle");
            System.out.println("5. Register vehicle entry/exit (RecordParking)");
            System.out.println("6. Show all parking records");
            System.out.println("7. Update a parking record");
            System.out.println("8. Delete a parking record");
            System.out.println("9. Number of vehicles entered on a specific date");
            System.out.println("10. Total revenue on a specific date");
            System.out.println("11. Exit");
            System.out.print("Select an option: ");

            if (scanner.hasNextInt()) {
                option = scanner.nextInt();
                scanner.nextLine(); 
            } else {
                System.out.println("Invalid option. Must be a number.");
                scanner.nextLine();
                continue;
            }

            switch (option) {
                case 1:
                    System.out.println("\n=== Register New Vehicle ===");

                    System.out.print("Enter vehicle type (CAR / MOTORCYCLE / BICYCLE): ");
                    String type = scanner.nextLine().trim().toUpperCase();

                    if (!persistence.isValidVehicleType(type)) {
                        System.out.println("Invalid vehicle type. Must be CAR, MOTORCYCLE, or BICYCLE.");
                        break;
                    }

                    System.out.print("Enter vehicle license plate: ");
                    String plate = scanner.nextLine().trim().toUpperCase();

                    if (persistence.findVehicleByLicensePlate(plate) != null) {
                        System.out.println("A vehicle with this plate already exists.");
                        break;
                    }

                    if (plate.length() != 6) {
                        System.out.println("The plate must have exactly 6 characters (3 letters followed by 3 numbers).");
                        break;
                    }

                    String letters = plate.substring(0, 3);
                    String numbers = plate.substring(3, 6);

                    if (!letters.matches("[A-Z]{3}")) {
                        System.out.println("The first three characters of the plate must be uppercase letters.");
                        break;
                    }

                    if (!numbers.matches("[0-9]{3}")) {
                        System.out.println("The last three characters of the plate must be numbers between 0 and 9.");
                        break;
                    }

                    System.out.print("Enter vehicle model year (YYYY): ");
                    int modelYear;
                    try {
                        modelYear = Integer.parseInt(scanner.nextLine().trim());
                        if (modelYear < 1945 || modelYear > 2025) {
                            System.out.println("Model year must be between 1945 and 2025.");
                            break;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("You must enter a valid number for the model year.");
                        break;
                    }

                    System.out.print("Enter owner's name: ");
                    String owner = scanner.nextLine().trim();

                    System.out.print("Enter vehicle color: ");
                    String color = scanner.nextLine().trim();

                    String result = persistence.addVehicle(plate, type, owner, String.valueOf(modelYear), color);
                    System.out.println(result);
                    break;

                case 2:
                    System.out.println("\n=== List of Registered Vehicles ===");
                    System.out.println(persistence.showAllVehicles());
                    break;

                case 3:
                    System.out.println("\n=== Update Vehicle ===");

                    System.out.print("Enter the license plate of the vehicle to update: ");
                    String plateToUpdate = scanner.nextLine().trim().toUpperCase();

                    if (persistence.findVehicleByLicensePlate(plateToUpdate) == null) {
                        System.out.println("No vehicle found with that plate.");
                        break;
                    }

                    System.out.print("Enter new vehicle type (CAR / MOTORCYCLE / BICYCLE): ");
                    String newType = scanner.nextLine().trim().toUpperCase();

                    if (!persistence.isValidVehicleType(newType)) {
                        System.out.println("Invalid vehicle type. Must be CAR, MOTORCYCLE, or BICYCLE.");
                        break;
                    }

                    System.out.print("Enter new owner's name: ");
                    String newOwner = scanner.nextLine().trim();

                    System.out.print("Enter new vehicle model year (YYYY): ");
                    String newModel = scanner.nextLine().trim();

                    int modelYearNew;
                    try {
                        modelYearNew = Integer.parseInt(newModel);
                        if (modelYearNew < 1945 || modelYearNew > 2025) {
                            System.out.println("Model year must be between 1945 and 2025.");
                            break;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("You must enter a valid number for the model year.");
                        break;
                    }

                    System.out.print("Enter new vehicle color: ");
                    String newColor = scanner.nextLine().trim();

                    System.out.println(
                        persistence.updateVehicleByPlate(plateToUpdate, newType, newOwner, String.valueOf(modelYearNew), newColor)
                            ? "Vehicle updated successfully."
                            : "Vehicle not updated."
                    );
                    break;

                case 4:
                    System.out.println("\n=== Delete Vehicle ===");
                    System.out.print("Enter the license plate of the vehicle to delete: ");
                    String plateToDelete = scanner.nextLine().trim().toUpperCase();
                    System.out.println(persistence.deleteVehicle(plateToDelete));
                    break;

                case 5:
                    System.out.println("\n=== Register Vehicle Entry/Exit ===");
                    System.out.print("Enter vehicle license plate: ");
                    String rpPlate = scanner.nextLine().trim().toUpperCase();

                    if (persistence.findVehicleByLicensePlate(rpPlate) == null) {
                        System.out.println("Vehicle not registered.");
                        break;
                    }

                    try {
                        System.out.println("Enter ENTRY date/time:");
                        System.out.print("Day (1-31): ");
                        int entryDay = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Month (1-12): ");
                        int entryMonth = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Year (YYYY): ");
                        int entryYear = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Hour (0-23): ");
                        int entryHour = Integer.parseInt(scanner.nextLine().trim());

                        LocalDateTime entryDate = persistence.validateDate(entryDay, entryMonth, entryYear, entryHour);
                        if (entryDate == null) {
                            System.out.println("Invalid entry date.");
                            break;
                        }

                        System.out.println("Enter EXIT date/time:");
                        System.out.print("Day (1-31): ");
                        int exitDay = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Month (1-12): ");
                        int exitMonth = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Year (YYYY): ");
                        int exitYear = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Hour (0-23): ");
                        int exitHour = Integer.parseInt(scanner.nextLine().trim());

                        LocalDateTime exitDate = persistence.validateDate(exitDay, exitMonth, exitYear, exitHour);
                        if (exitDate == null) {
                            System.out.println("Invalid exit date.");
                            break;
                        }

                        if (!exitDate.isAfter(entryDate)) {
                            System.out.println("Exit date must be after entry date.");
                            break;
                        }

                        System.out.println(persistence.addListRecordParking(rpPlate, entryDate, exitDate));

                    } catch (NumberFormatException e) {
                        System.out.println("Error: You must enter valid numbers for day, month, year, and hour.");
                    }
                    break;

                case 6:
                    System.out.println("\n=== All Parking Records ===");
                    System.out.println(persistence.showAllRecordParking());
                    break;

                case 7:
                    System.out.println("\n=== Update Parking Record ===");
                    System.out.print("Enter vehicle license plate: ");
                    String plateToFind = scanner.nextLine().trim().toUpperCase();

                    if (persistence.findVehicleByLicensePlate(plateToFind) == null) {
                        System.out.println("Vehicle not registered.");
                        break;
                    }

                    List<RecordParking> records = persistence.findRecordsByPlate(plateToFind);
                    if (records == null || records.isEmpty()) {
                        System.out.println("No parking records for this plate.");
                        break;
                    }

                    System.out.println("Records found:");
                    for (int i = 0; i < records.size(); i++) {
                        System.out.println(i + ": " + records.get(i));
                    }

                    System.out.print("Enter the index of the record to update: ");
                    int indexToUpdate2;
                    try {
                        indexToUpdate2 = Integer.parseInt(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid index.");
                        break;
                    }

                    if (indexToUpdate2 < 0 || indexToUpdate2 >= records.size()) {
                        System.out.println("Index out of range.");
                        break;
                    }

                    LocalDateTime oldEntry = records.get(indexToUpdate2).getEntryTime();
                    LocalDateTime oldDeparture = records.get(indexToUpdate2).getDepartureTime();

                    System.out.println("Enter new ENTRY date/time:");
                    try {
                        System.out.print("Day (1-31): ");
                        int entryDay2 = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Month (1-12): ");
                        int entryMonth2 = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Year (YYYY): ");
                        int entryYear2 = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Hour (0-23): ");
                        int entryHour2 = Integer.parseInt(scanner.nextLine().trim());

                        LocalDateTime entryDate2 = persistence.validateDate(entryDay2, entryMonth2, entryYear2, entryHour2);
                        if (entryDate2 == null) {
                            System.out.println("Invalid entry date.");
                            break;
                        }

                        System.out.println("Enter new EXIT date/time:");
                        System.out.print("Day (1-31): ");
                        int exitDay2 = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Month (1-12): ");
                        int exitMonth2 = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Year (YYYY): ");
                        int exitYear2 = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Hour (0-23): ");
                        int exitHour2 = Integer.parseInt(scanner.nextLine().trim());

                        LocalDateTime exitDate2 = persistence.validateDate(exitDay2, exitMonth2, exitYear2, exitHour2);
                        if (exitDate2 == null || !exitDate2.isAfter(entryDate2)) {
                            System.out.println("Invalid exit date or it is before entry date.");
                            break;
                        }

                        String result2 = persistence.updateRecordParking(
                                plateToFind, oldEntry, oldDeparture, entryDate2, exitDate2
                        );

                        System.out.println(result2);

                    } catch (NumberFormatException e) {
                        System.out.println("Error: You must enter valid numbers for date and time.");
                    }
                    break;

                case 8:
                    System.out.println("\n=== Delete Parking Record ===");
                    System.out.print("Enter vehicle license plate: ");
                    String plateToDeleteRecord = scanner.nextLine().trim().toUpperCase();

                    if (persistence.findVehicleByLicensePlate(plateToDeleteRecord) == null) {
                        System.out.println("Vehicle not registered.");
                        break;
                    }

                    List<RecordParking> recordsToDelete = persistence.findRecordsByPlate(plateToDeleteRecord);
                    if (recordsToDelete == null || recordsToDelete.isEmpty()) {
                        System.out.println("No parking records for this plate.");
                        break;
                    }

                    System.out.println("Records found:");
                    for (int i = 0; i < recordsToDelete.size(); i++) {
                        System.out.println(i + ": " + recordsToDelete.get(i));
                    }

                    System.out.print("Enter the index of the record to delete: ");
                    int indexToDelete = -1;
                    try {
                        indexToDelete = scanner.nextInt();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("You must enter an integer as index.");
                        scanner.nextLine(); 
                        break;
                    }

                    if (indexToDelete < 0) {
                        System.out.println("Index cannot be negative.");
                        break;
                    }

                    if (indexToDelete >= recordsToDelete.size()) {
                        System.out.println("Index out of range of available records.");
                        break;
                    }

                    RecordParking recordToDelete = recordsToDelete.get(indexToDelete);
                    String deleteResult = persistence.deleteRecordParking(
                            recordToDelete.getLicensePlate(),
                            recordToDelete.getEntryTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                            recordToDelete.getDepartureTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    );

                    System.out.println(deleteResult);
                    break;

                case 9:
                    System.out.println("\n=== Number of Vehicles Entered on a Specific Date ===");

                    System.out.print("Enter DAY (1-31): ");
                    String dayStr = scanner.nextLine().trim();

                    System.out.print("Enter MONTH (1-12): ");
                    String monthStr = scanner.nextLine().trim();

                    System.out.print("Enter YEAR (YYYY): ");
                    String yearStr = scanner.nextLine().trim();

                    int day, month, year;
                    try {
                        day = Integer.parseInt(dayStr);
                        month = Integer.parseInt(monthStr);
                        year = Integer.parseInt(yearStr);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Must be numeric.");
                        break;
                    }

                    LocalDateTime validatedDate = persistence.validateDate(day, month, year, 0);
                    if (validatedDate == null) {
                        System.out.println("Invalid date. Try again.");
                        break;
                    }

                    LocalDate targetDate = validatedDate.toLocalDate();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                    int countVehicles = persistence.countVehiclesByDate(targetDate);

                    if (countVehicles > 0) {
                        System.out.println("Number of vehicles entered on " + targetDate.format(formatter) + ": " + countVehicles);
                    } else {
                        System.out.println("No vehicles registered on " + targetDate.format(formatter) + ".");
                    }
                    break;

                case 10:
                    System.out.println("\n=== Total Revenue on a Specific Date ===");

                    System.out.print("Enter DAY (1-31): ");
                    String dayStr10 = scanner.nextLine().trim();
                    System.out.print("Enter MONTH (1-12): ");
                    String monthStr10 = scanner.nextLine().trim();
                    System.out.print("Enter YEAR (YYYY): ");
                    String yearStr10 = scanner.nextLine().trim();

                    int day10, month10, year10;

                    try {
                        day10 = Integer.parseInt(dayStr10);
                        month10 = Integer.parseInt(monthStr10);
                        year10 = Integer.parseInt(yearStr10);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input. Must enter integers.");
                        break;
                    }

                    LocalDateTime dateTime10 = persistence.validateDate(day10, month10, year10, 0);
                    if (dateTime10 == null) {
                        System.out.println("Invalid date.");
                        break;
                    }

                    LocalDate targetDate10 = dateTime10.toLocalDate();
                    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    double totalRevenue = persistence.totalRevenueByDate(targetDate10);

                    if (totalRevenue > 0) {
                        System.out.println("Total revenue on " + targetDate10.format(formatter2) + ": $" + totalRevenue);
                    } else {
                        System.out.println("ℹ No revenue recorded on " + targetDate10.format(formatter2));
                    }
                    break;

                case 11:
                    System.out.println("\nExiting the system. See you soon!\n");
                    break;

                default:
                    System.out.println("\nInvalid option.\n");
            }

        } while (option != 11);

        scanner.close();
    }
}
