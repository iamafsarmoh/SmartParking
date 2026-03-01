package com.parkinglot.model;

public class ParkingSpot {
    private final String id;
    private final SpotType spotType;
    private boolean isAvailable;

    public ParkingSpot(String id, SpotType spotType) {
        this.id = id;
        this.spotType = spotType;
        this.isAvailable = true;
    }

    public synchronized boolean isAvailable() {
        return isAvailable;
    }

    public synchronized void occupy() {
        isAvailable = false;
    }

    public synchronized void vacate() {
        isAvailable = true;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public String getId() {
        return id;
    }
}