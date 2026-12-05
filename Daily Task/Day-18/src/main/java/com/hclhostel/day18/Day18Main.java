package com.hclhostel.day18;

import java.util.List;

public final class Day18Main {
    private Day18Main() {
    }

    public static void main(String[] args) {
        ResidentDirectory directory = new ResidentDirectory(List.of(
                new ResidentDirectory.Resident("S01", "Asha", "A-101"),
                new ResidentDirectory.Resident("S02", "Ravi", "B-201"),
                new ResidentDirectory.Resident("S03", "Meena", "C-301")));

        boolean reproduceDefect = args.length > 0
                && "--defect".equalsIgnoreCase(args[0]);
        String residentId = args.length > 1 ? args[1] : "S02";

        System.out.println("Day 18: Maven, Debugging, and Copilot");
        try {
            ResidentDirectory.Resident resident = reproduceDefect
                    ? directory.findResidentDefective(residentId)
                    : directory.findResident(residentId);

            System.out.println("Found: " + resident.name()
                    + " in room " + resident.room());
        } catch (RuntimeException exception) {
            System.out.println("Exception: " + exception);
            printFirstApplicationFrame(exception);
            printCopilotPrompt();
        }
    }

    private static void printFirstApplicationFrame(Throwable exception) {
        for (StackTraceElement element : exception.getStackTrace()) {
            if (element.getClassName().startsWith("com.hclhostel.day18")) {
                System.out.println("Application frame: "
                        + element.getClassName() + "."
                        + element.getMethodName() + " ("
                        + element.getFileName() + ":"
                        + element.getLineNumber() + ")");
                return;
            }
        }
    }

    private static void printCopilotPrompt() {
        System.out.println("Copilot prompt:");
        System.out.println("Explain this exception using the source and trace only.");
        System.out.println("Identify the type, source, likely root cause, and next step.");
    }
}
