package com.example.assignment8.service;

public final class RoomCapacityRules {

    public static final int MINIMUM_ALLOCATION = 1;
    public static final int MINIMUM_CAPACITY = 1;

    private RoomCapacityRules() {
    }

    public static boolean canAllocate(int occupied, int capacity, int requestedBeds) {
        return requestedBeds >= MINIMUM_ALLOCATION
                && occupied >= 0
                && capacity >= MINIMUM_CAPACITY
                && occupied + requestedBeds <= capacity;
    }
}
