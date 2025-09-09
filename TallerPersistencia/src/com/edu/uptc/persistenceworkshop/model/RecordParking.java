package com.edu.uptc.persistenceworkshop.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class RecordParking {
    private String licensePlate;
    private LocalDateTime entryTime;      // Fecha y hora de entrada
    private LocalDateTime departureTime;  // Fecha y hora de salida
    private double total;

    // Formato con fecha y hora: dd/MM/yyyy HH:mm
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ✅ Constructor vacío
    public RecordParking() {
    }

    // ✅ Constructor con parámetros
    public RecordParking(String licensePlate, LocalDateTime entryTime, LocalDateTime departureTime, double total) {
        this.licensePlate = licensePlate;
        this.entryTime = entryTime;
        this.departureTime = departureTime;
        this.total = total;
    }

    // ✅ Getters y Setters
    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    // ✅ Métodos para devolver fecha y hora formateadas
    public String getEntryTimeFormatted() {
        return entryTime != null ? entryTime.format(FORMATTER) : "";
    }

    public String getDepartureTimeFormatted() {
        return departureTime != null ? departureTime.format(FORMATTER) : "";
    }

    // ✅ Métodos para asignar fecha y hora desde String con validación
    public boolean setEntryTimeFromString(String dateTime) {
        try {
            this.entryTime = LocalDateTime.parse(dateTime, FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false; // Fecha inválida
        }
    }

    public boolean setDepartureTimeFromString(String dateTime) {
        try {
            this.departureTime = LocalDateTime.parse(dateTime, FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false; // Fecha inválida
        }
    }

    @Override
    public String toString() {
        return "Placa: " + licensePlate +
                " | Entrada: " + getEntryTimeFormatted() +
                " | Salida: " + getDepartureTimeFormatted() +
                " | Total: $" + total;
    }
}
