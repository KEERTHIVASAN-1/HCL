package com.hclhostel.day17;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class Day17MainTest {
    @Test
    void allocatesResidentToAvailableRoom() {
        HostelAllocationService service = new HostelAllocationService(Map.of(
                "A-101", new HostelAllocationService.Room(2)));

        HostelAllocationService.Allocation allocation =
                service.allocate("S02", "A-101");

        assertEquals("S02", allocation.residentId());
        assertEquals("A-101", allocation.roomId());
    }

    @Test
    void rejectsUnknownRoomInsteadOfReturningNull() {
        HostelAllocationService service = new HostelAllocationService(Map.of(
                "A-101", new HostelAllocationService.Room(2)));

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> service.allocate("S02", "C-301"));

        assertEquals("Unknown room: C-301", exception.getMessage());
    }

    @Test
    void rejectsRoomWithoutBeds() {
        HostelAllocationService service = new HostelAllocationService(Map.of(
                "B-201", new HostelAllocationService.Room(0)));

        IllegalStateException exception =
                assertThrows(IllegalStateException.class,
                        () -> service.allocate("S02", "B-201"));

        assertTrue(exception.getMessage().contains("no available beds"));
    }

    @Test
    void summarizesNullPointerExceptionAndApplicationFrame() {
        NullPointerException exception = new NullPointerException("room is null");
        String summary = StackTraceAnalyzer.summarize(exception);

        assertTrue(summary.contains("java.lang.NullPointerException: room is null"));
        assertTrue(summary.contains("First application frame:"));
    }
}
