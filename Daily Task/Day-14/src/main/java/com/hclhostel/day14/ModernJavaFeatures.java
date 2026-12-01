package com.hclhostel.day14;

import com.hclhostel.day14.HostelModel.Person;
import com.hclhostel.day14.HostelModel.Room;
import com.hclhostel.day14.HostelModel.Student;
import com.hclhostel.day14.HostelModel.Warden;

/**
 * 5. Java 9-21 Key Features
 *    - records, sealed classes, text blocks, switch expressions, var, pattern matching.
 *    (The model classes themselves are defined in HostelModel.java.)
 */
public final class ModernJavaFeatures {

    private ModernJavaFeatures() {
    }

    public static void run() {
        System.out.println("\n=== 5. Java 9-21 Key Features ===");

        // var (Java 10): local type inference. Use it when the type is obvious from the right side.
        var student = new Student("S3", "Meena", "meena@campus.edu");
        System.out.println("var student   : " + student); // records print nicely via toString()

        // Records (Java 16) + compact constructor validation.
        var room = new Room("C-301", "C", 2, 0);
        System.out.println("record room   : " + room + ", free=" + room.freeBeds());

        // Sealed hierarchy + pattern-matching switch (Java 21) below.
        Person[] people = {
                student,
                new Student("S4", "Kiran", "kiran@campus.edu"),
                new Warden("W2", "Gopal", "Day")
        };
        for (Person person : people) {
            System.out.println("describe      : " + describe(person));
        }

        // Text block (Java 15): multi-line string with no escaping. %s = formatted().
        String receipt = """
                HOSTEL RECEIPT
                --------------
                Student : %s
                Room    : %s
                """.formatted(student.name(), room.number());
        System.out.println(receipt);

        // Switch expression (Java 14): returns a value, uses arrow syntax, no fall-through bugs.
        int beds = 2;
        String roomType = switch (beds) {
            case 1 -> "Single";
            case 2 -> "Double";
            case 3 -> "Triple";
            default -> "Unknown";
        };
        System.out.println("Room type     : " + roomType);
    }

    // Pattern matching for switch (Java 21): match the type and bind a variable,
    // with NO manual cast. It is exhaustive because Person is sealed (Student | Warden only).
    private static String describe(Person person) {
        return switch (person) {
            case Student s -> "Student " + s.name() + " <" + s.email() + ">";
            case Warden w -> "Warden " + w.name() + " (" + w.shift() + " shift)";
        };
    }
}
