package com.hclhostel.day17;

import java.util.Map;

public final class Day17Main {
    private Day17Main() {
    }

    public static void main(String[] args) {
        Map<String, HostelAllocationService.Room> rooms = Map.of(
                "A-101", new HostelAllocationService.Room(2),
                "B-201", new HostelAllocationService.Room(0));

        HostelAllocationService service = new HostelAllocationService(rooms);
        boolean legacyBug = args.length > 0 && "--legacy-bug".equalsIgnoreCase(args[0]);

        System.out.println("Day 17: AI-Assisted Debugging");
        if (legacyBug) {
            try {
                service.legacyAllocate("S02", "C-301");
            } catch (NullPointerException exception) {
                System.out.println(exception);
                System.out.println(StackTraceAnalyzer.summarize(exception));
                printCopilotPrompt();
                return;
            }
        }

        try {
            HostelAllocationService.Allocation allocation =
                    service.allocate("S02", "A-101");
            System.out.println("Allocated " + allocation.residentId()
                    + " to " + allocation.roomId());
        } catch (RuntimeException exception) {
            System.out.println(exception);
            System.out.println(StackTraceAnalyzer.summarize(exception));
        }
    }

    private static void printCopilotPrompt() {
        System.out.println("Copilot prompt:");
        System.out.println("Explain this NPE, identify the source line and likely root cause,");
        System.out.println("suggest the smallest fix, and propose a missing-room regression test.");
    }
}
