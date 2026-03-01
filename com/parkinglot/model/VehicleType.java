package com.parkinglot.model;

public enum VehicleType {
    MOTORCYCLE(1),   // fits in SMALL, MEDIUM, LARGE
    CAR(2),          // fits in MEDIUM, LARGE
    BUS(3);          // fits only LARGE

    private final int sizeCode;

    VehicleType(int sizeCode) {
        this.sizeCode = sizeCode;
    }

    public int getSizeCode() {
        return sizeCode;
    }
}