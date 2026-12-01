package com.hclhostel.assessment;

import com.hclhostel.assessment.HostelModel.Allocation;
import com.hclhostel.assessment.HostelModel.HostelException;
import com.hclhostel.assessment.HostelModel.Person;
import com.hclhostel.assessment.HostelModel.Student;

import java.util.List;
import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        HostelService hostelService = new HostelService();
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running && scanner.hasNextLine()) {
                printMenu();
                Integer choice = readInteger(scanner, "Choose an option: ");
                if (choice == null) {
                    break;
                }
                try {
                    switch (choice) {
                        case 1:
                            registerStudent(scanner, hostelService);
                            break;
                        case 2:
                            allocateBed(scanner, hostelService);
                            break;
                        case 3:
                            showStudents(hostelService);
                            break;
                        case 4:
                            showAvailableBeds(hostelService);
                            break;
                        case 5:
                            System.out.println("Goodbye.");
                            running = false;
                            break;
                        default:
                            System.out.println("Invalid menu option. Choose 1 to 5.");
                    }
                } catch (HostelException | IllegalArgumentException exception) {
                    System.out.println("Error: " + exception.getMessage());
                } finally {
                    System.out.println();
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("=== Hostel Management ===");
        System.out.println("1. Register student");
        System.out.println("2. Allocate bed");
        System.out.println("3. View students");
        System.out.println("4. View available beds");
        System.out.println("5. Exit");
    }

    private static void registerStudent(Scanner scanner, HostelService hostelService)
            throws HostelException {
        String id = readLine(scanner, "Student ID: ");
        String name = readLine(scanner, "Student name: ");
        String email = readLine(scanner, "Student email: ");
        if (id == null || name == null || email == null) {
            return;
        }

        Student student = hostelService.registerStudent(id, name, email);
        Person registeredPerson = student;
        System.out.println("Student registered: " + registeredPerson.getDetails());
    }

    private static void allocateBed(Scanner scanner, HostelService hostelService)
            throws HostelException {
        showAvailableBeds(hostelService);
        if (hostelService.getAvailableBeds().isEmpty()) {
            return;
        }

        String studentId = readLine(scanner, "Student ID: ");
        String roomNumber = readLine(scanner, "Room number: ");
        Integer bedNumber = readInteger(scanner, "Bed number: ");
        if (studentId == null || roomNumber == null || bedNumber == null) {
            return;
        }

        Allocation allocation = hostelService.allocateBed(studentId, roomNumber, bedNumber);
        System.out.println("Bed allocated to " + allocation.getStudentId() + ": "
                + allocation.getRoomNumber() + "-B" + allocation.getBedNumber());
    }

    private static void showStudents(HostelService hostelService) {
        List<Student> students = hostelService.getStudents();
        if (students.isEmpty()) {
            System.out.println("No students are registered.");
            return;
        }
        System.out.println("--- Registered students ---");
        for (Student student : students) {
            Person person = student;
            System.out.println(person.getDetails());
        }
    }

    private static void showAvailableBeds(HostelService hostelService) {
        List<String> availableBeds = hostelService.getAvailableBeds();
        if (availableBeds.isEmpty()) {
            System.out.println("No beds are currently available.");
            return;
        }
        System.out.println("--- Available beds ---");
        for (String bed : availableBeds) {
            System.out.println(bed);
        }
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static Integer readInteger(Scanner scanner, String prompt) {
        while (scanner.hasNextLine()) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Invalid number. Please enter a whole number.");
            }
        }
        return null;
    }
}
