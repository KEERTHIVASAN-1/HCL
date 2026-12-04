package com.hclhostel.day16;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Day16MainTest {
    @Test
    void findsResidentIgnoringCase() {
        assertEquals("Ravi", Day16Main.findResident("s02").orElseThrow().name());
    }

    @Test
    void returnsEmptyWhenResidentIsMissing() {
        assertTrue(Day16Main.findResident("S99").isEmpty());
    }
}
