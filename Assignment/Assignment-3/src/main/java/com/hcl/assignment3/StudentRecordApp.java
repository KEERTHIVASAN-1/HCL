package com.hcl.assignment3;

import java.util.List;
import java.util.Optional;

public final class StudentRecordApp {
    private record Student(String id, String name, int marks) {
    }

    private static final List<Student> STUDENTS = List.of(
            new Student("S01", "Asha", 88),
            new Student("S02", "Ravi", 45),
            new Student("S03", "Meena", 72));

    private StudentRecordApp() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            findStudent(args[0]);
            return;
        }

        System.out.println("Student records:");
        STUDENTS.forEach(System.out::println);
    }

    private static void findStudent(String id) {
        Optional<Student> student = STUDENTS.stream()
                .filter(candidate -> candidate.id().equalsIgnoreCase(id))
                .findFirst();

        student.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("No student found with ID: " + id));
    }
}
