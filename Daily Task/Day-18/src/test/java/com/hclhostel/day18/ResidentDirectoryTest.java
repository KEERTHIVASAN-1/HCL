package com.hclhostel.day18;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ResidentDirectoryTest {
    private final ResidentDirectory directory = new ResidentDirectory(List.of(
            new ResidentDirectory.Resident("S01", "Asha", "A-101"),
            new ResidentDirectory.Resident("S02", "Ravi", "B-201")));

    @Test
    void findsResidentIgnoringCaseAndWhitespace() {
        ResidentDirectory.Resident resident =
                directory.findResident(" s02 ");

        assertEquals("Ravi", resident.name());
        assertEquals("B-201", resident.room());
    }

    @Test
    void rejectsBlankResidentId() {
        assertThrows(IllegalArgumentException.class,
                () -> directory.findResident(" "));
    }

    @Test
    void rejectsUnknownResidentWithClearMessage() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> directory.findResident("S99"));

        assertTrue(exception.getMessage().contains("Resident not found"));
    }

    @Test
    void defectiveMethodThrowsNoSuchElementForUnknownResident() {
        assertThrows(java.util.NoSuchElementException.class,
                () -> directory.findResidentDefective("S99"));
    }
}
