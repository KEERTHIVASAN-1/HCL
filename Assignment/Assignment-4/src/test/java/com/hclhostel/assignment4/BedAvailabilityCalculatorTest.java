package com.hclhostel.assignment4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BedAvailabilityCalculatorTest {
    @Test
    void returnsAvailableBedCount() {
        assertEquals(3, BedAvailabilityCalculator.calculateAvailableBeds(4, 1));
    }

    @Test
    void returnsZeroWhenRoomIsFull() {
        assertEquals(0, BedAvailabilityCalculator.calculateAvailableBeds(4, 4));
    }

    @Test
    void rejectsOccupiedBedsAboveCapacity() {
        assertThrows(IllegalArgumentException.class,
                () -> BedAvailabilityCalculator.calculateAvailableBeds(4, 5));
    }
}
