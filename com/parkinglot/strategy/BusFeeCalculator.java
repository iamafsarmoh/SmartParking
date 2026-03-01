package com.parkinglot.strategy;

public class BusFeeCalculator implements FeeCalculator {
    private static final double RATE_PER_HOUR = 10.0;

    @Override
    public double calculateFee(long hours) {
        return hours * RATE_PER_HOUR;
    }
}