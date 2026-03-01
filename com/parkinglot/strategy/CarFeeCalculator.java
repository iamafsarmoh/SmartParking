package com.parkinglot.strategy;

public class CarFeeCalculator implements FeeCalculator {
    private static final double RATE_PER_HOUR = 5.0;

    @Override
    public double calculateFee(long hours) {
        return hours * RATE_PER_HOUR;
    }
}