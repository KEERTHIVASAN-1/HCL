package com.hclhostel.assignment4;

public final class Assignment4Main {
    private Assignment4Main() {
    }

    public static void main(String[] args) {
        boolean useDefect = args.length > 0 && "--defect".equalsIgnoreCase(args[0]);
        boolean useInvalidInput = args.length > 0 && "--invalid".equalsIgnoreCase(args[0]);

        int capacity = 4;
        int occupiedBeds = useInvalidInput ? 5 : 1;
        int availableBeds = useDefect
                ? BedAvailabilityCalculator.defectiveCalculation(capacity, occupiedBeds)
                : BedAvailabilityCalculator.calculateAvailableBeds(capacity, occupiedBeds);

        System.out.println("Assignment 4: Maven + AI-Assisted Debugging");
        System.out.println("Capacity: " + capacity);
        System.out.println("Occupied: " + occupiedBeds);
        System.out.println("Available: " + availableBeds);
    }
}
