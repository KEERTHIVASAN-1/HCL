package com.hclhostel.assignment4;

public final class BedAvailabilityCalculator {
    private BedAvailabilityCalculator() {
    }

    public static int defectiveCalculation(int capacity, int occupiedBeds) {
        validate(capacity, occupiedBeds);
        return capacity - occupiedBeds + 1;
    }

    public static int calculateAvailableBeds(int capacity, int occupiedBeds) {
        validate(capacity, occupiedBeds);
        return capacity - occupiedBeds;
    }

    private static void validate(int capacity, int occupiedBeds) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity must not be negative");
        }
        if (occupiedBeds < 0) {
            throw new IllegalArgumentException("Occupied beds must not be negative");
        }
        if (occupiedBeds > capacity) {
            throw new IllegalArgumentException("Occupied beds must not exceed capacity");
        }
    }
}
