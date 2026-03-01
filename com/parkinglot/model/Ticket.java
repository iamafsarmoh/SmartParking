package com.parkinglot.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Ticket {
    private static long counter = 0;
    private final long id;
    private final Vehicle vehicle;
    private final ParkingSpot spot;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double fee;

    public Ticket(Vehicle vehicle, ParkingSpot spot) {
        this.id = ++counter;
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = LocalDateTime.now();
    }

    public void setExit() {
        this.exitTime = LocalDateTime.now();
    }

    public long getDurationHours() {
        if (exitTime == null) return 0;
        // Round up to the nearest hour
        long minutes = ChronoUnit.MINUTES.between(entryTime, exitTime);
        return (minutes + 59) / 60; // ceiling division
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public double getFee() {
        return fee;
    }

    public ParkingSpot getSpot() {
        return spot;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }
    public long getId(){
        return id;
    }
   
}