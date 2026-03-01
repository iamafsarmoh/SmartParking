package com.parkinglot.service;

import com.parkinglot.model.*;
import com.parkinglot.strategy.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingLot {
    private static ParkingLot instance;
    private final List<ParkingFloor> floors;
    // Available spots per spot type for quick allocation
    private final Map<SpotType, Queue<ParkingSpot>> availableSpots;
    // Active tickets mapping license -> ticket for fast lookup on exit
    private final Map<String, Ticket> activeTickets;
    private final ReentrantLock lock = new ReentrantLock();

    private ParkingLot() {
        floors = new ArrayList<>();
        availableSpots = new ConcurrentHashMap<>();
        activeTickets = new ConcurrentHashMap<>();
        // Initialize available spot queues
        for (SpotType type : SpotType.values()) {
            availableSpots.put(type, new LinkedList<>());
        }
    }

    public static ParkingLot getInstance() {
        if (instance == null) {
            synchronized (ParkingLot.class) {
                if (instance == null) {
                    instance = new ParkingLot();
                }
            }
        }
        return instance;
    }

    // Add a floor during initialization
    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
        for (ParkingSpot spot : floor.getSpots()) {
            if (spot.isAvailable()) {
                availableSpots.get(spot.getSpotType()).offer(spot);
            }
        }
    }

    // Vehicle entry – allocates spot and returns ticket
    public Ticket vehicleEntry(Vehicle vehicle) {
        lock.lock();
        try {
            // Find suitable spot type (smallest that fits)
            SpotType requiredSpotType = findSuitableSpotType(vehicle.getType());
            if (requiredSpotType == null) {
                throw new RuntimeException("No spot available for vehicle: " + vehicle.getLicensePlate());
            }

            Queue<ParkingSpot> queue = availableSpots.get(requiredSpotType);
            ParkingSpot spot = queue.poll();
            if (spot == null) {
                // Try larger spot types if exact match not available
                for (SpotType larger : SpotType.values()) {
                    if (larger.getSize() > requiredSpotType.getSize() && !availableSpots.get(larger).isEmpty()) {
                        spot = availableSpots.get(larger).poll();
                        if (spot != null) break;
                    }
                }
            }

            if (spot == null) {
                throw new RuntimeException("No spot available for vehicle: " + vehicle.getLicensePlate());
            }

            spot.occupy(); // mark occupied
            Ticket ticket = new Ticket(vehicle, spot);
            activeTickets.put(vehicle.getLicensePlate(), ticket);
            return ticket;
        } finally {
            lock.unlock();
        }
    }

    // Vehicle exit – releases spot and calculates fee
    public double vehicleExit(String licensePlate) {
        lock.lock();
        try {
            Ticket ticket = activeTickets.remove(licensePlate);
            if (ticket == null) {
                throw new RuntimeException("No active ticket for vehicle: " + licensePlate);
            }
            ParkingSpot spot = ticket.getSpot();
            spot.vacate(); // free the spot

            // Return spot to available queue
            availableSpots.get(spot.getSpotType()).offer(spot);

            ticket.setExit();
            long hours = ticket.getDurationHours();
            FeeCalculator calculator = getCalculator(ticket.getVehicle().getType());
            double fee = calculator.calculateFee(hours);
            ticket.setFee(fee);
            return fee;
        } finally {
            lock.unlock();
        }
    }

    private SpotType findSuitableSpotType(VehicleType vehicle) {
        for (SpotType spotType : SpotType.values()) {
            if (spotType.canFit(vehicle)) {
                return spotType;
            }
        }
        return null;
    }

    private FeeCalculator getCalculator(VehicleType type) {
        switch (type) {
            case MOTORCYCLE:
                return new MotorcycleFeeCalculator();
            case CAR:
                return new CarFeeCalculator();
            case BUS:
                return new BusFeeCalculator();
            default:
                throw new IllegalArgumentException("Unknown vehicle type");
        }
    }

    // For real-time availability display
    public Map<SpotType, Integer> getAvailability() {
        Map<SpotType, Integer> availability = new HashMap<>();
        for (SpotType type : SpotType.values()) {
            availability.put(type, availableSpots.get(type).size());
        }
        return availability;
    }

    // Check if a vehicle is currently parked (for validation)
    public boolean isVehicleParked(String licensePlate) {
        return activeTickets.containsKey(licensePlate);
    }
}