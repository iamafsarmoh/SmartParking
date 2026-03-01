package com.parkinglot.strategy;

public class MotorcycleFeeCalculator implements FeeCalculator {
    private static final double RATE_PER_HOUR = 2.0;

    @Override
    public double calculateFee(long hours) {
        return hours * RATE_PER_HOUR;
    }
}