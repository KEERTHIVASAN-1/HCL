package com.hclhostel.assessment;

import java.util.Locale;

public final class HostelModel {
    private HostelModel() {
    }

    public abstract static class Person {
        private final String id;
        private final String name;

        protected Person(String id, String name) {
            this.id = requireText(id, "Student ID").toUpperCase(Locale.ROOT);
            this.name = requireText(name, "Student name");
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public abstract String getRole();

        public String getDetails() {
            return getRole() + " ID: " + id + ", name: " + name;
        }
    }

    public static final class Student extends Person {
        private final String email;

        public Student(String id, String name, String email) {
            super(id, name);
            this.email = requireText(email, "Email").toLowerCase(Locale.ROOT);
            if (!this.email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
                throw new IllegalArgumentException("Enter a valid email address.");
            }
        }

        public String getEmail() {
            return email;
        }

        @Override
        public String getRole() {
            return "Student";
        }

        @Override
        public String getDetails() {
            return super.getDetails() + ", email: " + email;
        }
    }

    public static final class Room {
        private final String roomNumber;
        private final int capacity;

        public Room(String roomNumber, int capacity) {
            this.roomNumber = requireText(roomNumber, "Room number").toUpperCase(Locale.ROOT);
            if (capacity <= 0) {
                throw new IllegalArgumentException("Room capacity must be greater than zero.");
            }
            this.capacity = capacity;
        }

        public String getRoomNumber() {
            return roomNumber;
        }

        public int getCapacity() {
            return capacity;
        }
    }

    public static final class Allocation {
        private final String studentId;
        private final String roomNumber;
        private final int bedNumber;

        public Allocation(String studentId, String roomNumber, int bedNumber) {
            this.studentId = studentId;
            this.roomNumber = roomNumber;
            this.bedNumber = bedNumber;
        }

        public String getStudentId() {
            return studentId;
        }

        public String getRoomNumber() {
            return roomNumber;
        }

        public int getBedNumber() {
            return bedNumber;
        }
    }

    public static final class HostelException extends Exception {
        private static final long serialVersionUID = 1L;

        public HostelException(String message) {
            super(message);
        }
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}
