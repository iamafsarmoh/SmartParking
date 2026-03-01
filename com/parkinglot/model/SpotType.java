package com.parkinglot.model;

public enum SpotType {
    SMALL(1),   // can hold MOTORCYCLE
    MEDIUM(2),  // can hold MOTORCYCLE, CAR
    LARGE(3);   // can hold all

    private final int size;

    SpotType(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }

    public boolean canFit(VehicleType vehicle) {
        return this.size >= vehicle.getSizeCode();
    }
}