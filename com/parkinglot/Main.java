package com.parkinglot;

import com.parkinglot.model.*;
import com.parkinglot.service.ParkingLot;

import java.util.*;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ParkingLot parkingLot = ParkingLot.getInstance();

    public static void main(String[] args) {
        initializeParkingLot();
        System.out.println("=== Smart Parking Lot System ===");

        while (true) {
            printMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    handleVehicleEntry();
                    break;
                case 2:
                    handleVehicleExit();
                    break;
                case 3:
                    showAvailability();
                    break;
                case 4:
                    System.out.println("Exiting... Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void initializeParkingLot() {
        // Create a few floors with spots for demonstration
        List<ParkingSpot> floor1Spots = Arrays.asList(
                new ParkingSpot("A1", SpotType.SMALL),
                new ParkingSpot("A2", SpotType.MEDIUM),
                new ParkingSpot("A3", SpotType.LARGE),
                new ParkingSpot("A4", SpotType.MEDIUM),
                new ParkingSpot("A5", SpotType.SMALL)
        );
        parkingLot.addFloor(new ParkingFloor(1, floor1Spots));

        List<ParkingSpot> floor2Spots = Arrays.asList(
                new ParkingSpot("B1", SpotType.MEDIUM),
                new ParkingSpot("B2", SpotType.LARGE),
                new ParkingSpot("B3", SpotType.LARGE),
                new ParkingSpot("B4", SpotType.SMALL),
                new ParkingSpot("B5", SpotType.MEDIUM)
        );
        parkingLot.addFloor(new ParkingFloor(2, floor2Spots));

        System.out.println("Parking lot initialized with 2 floors and 10 spots.");
    }

    private static void printMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1. Park a vehicle (entry)");
        System.out.println("2. Exit a vehicle");
        System.out.println("3. Show available spots");
        System.out.println("4. Exit program");
    }

    private static void handleVehicleEntry() {
        System.out.println("\n--- Vehicle Entry ---");
        String license = readString("Enter license plate: ");

        // Check if already parked
        if (parkingLot.isVehicleParked(license)) {
            System.out.println("Vehicle with license " + license + " is already parked.");
            return;
        }

        System.out.println("Select vehicle type:");
        System.out.println("1. Motorcycle");
        System.out.println("2. Car");
        System.out.println("3. Bus");
        int typeChoice = readInt("Choice: ");

        VehicleType vehicleType;
        switch (typeChoice) {
            case 1:
                vehicleType = VehicleType.MOTORCYCLE;
                break;
            case 2:
                vehicleType = VehicleType.CAR;
                break;
            case 3:
                vehicleType = VehicleType.BUS;
                break;
            default:
                System.out.println("Invalid vehicle type. Entry cancelled.");
                return;
        }

        Vehicle vehicle = new Vehicle(license, vehicleType);

        try {
            Ticket ticket = parkingLot.vehicleEntry(vehicle);
            System.out.println("Vehicle parked successfully!");
            System.out.println("Ticket ID: " + ticket.getId());
            System.out.println("Allocated spot: " + ticket.getSpot().getId());
            System.out.println("Entry time: " + ticket.getEntryTime());
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleVehicleExit() {
        System.out.println("\n--- Vehicle Exit ---");
        String license = readString("Enter license plate: ");

        if (!parkingLot.isVehicleParked(license)) {
            System.out.println("No vehicle with license " + license + " is currently parked.");
            return;
        }

        try {
            double fee = parkingLot.vehicleExit(license);
            System.out.printf("Vehicle exited. Parking fee: $%.2f%n", fee);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void showAvailability() {
        System.out.println("\n--- Available Spots ---");
        Map<SpotType, Integer> availability = parkingLot.getAvailability();
        for (SpotType type : SpotType.values()) {
            System.out.println(type + ": " + availability.get(type) + " spots");
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}