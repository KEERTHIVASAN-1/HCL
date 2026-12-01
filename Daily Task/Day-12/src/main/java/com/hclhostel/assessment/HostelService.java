package com.hclhostel.assessment;

import com.hclhostel.assessment.HostelModel.Allocation;
import com.hclhostel.assessment.HostelModel.HostelException;
import com.hclhostel.assessment.HostelModel.Room;
import com.hclhostel.assessment.HostelModel.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HostelService {
    private final Map<String, Student> studentsById = new LinkedHashMap<>();
    private final Map<String, Allocation> allocationsByStudentId = new HashMap<>();
    private final List<Room> rooms = new ArrayList<>();

    public HostelService() {
        rooms.add(new Room("A-101", 2));
        rooms.add(new Room("A-102", 1));
        rooms.add(new Room("B-201", 2));
    }

    public Student registerStudent(String id, String name, String email)
            throws HostelException {
        return registerStudent(new Student(id, name, email));
    }

    public Student registerStudent(Student student) throws HostelException {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }
        if (studentsById.containsKey(student.getId())) {
            throw new HostelException("Student ID already exists: " + student.getId());
        }
        for (Student registeredStudent : studentsById.values()) {
            if (registeredStudent.getEmail().equalsIgnoreCase(student.getEmail())) {
                throw new HostelException("Email already exists: " + student.getEmail());
            }
        }
        studentsById.put(student.getId(), student);
        return student;
    }

    public Allocation allocateBed(String studentId, String roomNumber, int bedNumber)
            throws HostelException {
        String checkedStudentId = normalize(studentId, "Student ID");
        String checkedRoomNumber = normalize(roomNumber, "Room number");
        Student student = studentsById.get(checkedStudentId);
        if (student == null) {
            throw new HostelException("Student not found: " + checkedStudentId);
        }
        if (allocationsByStudentId.containsKey(checkedStudentId)) {
            throw new HostelException("Student already has a bed allocation: " + checkedStudentId);
        }

        Room room = findRoom(checkedRoomNumber);
        if (room == null) {
            throw new HostelException("Room not found: " + checkedRoomNumber);
        }
        if (bedNumber < 1 || bedNumber > room.getCapacity()) {
            throw new HostelException(
                    "Bed number must be between 1 and " + room.getCapacity() + " for room "
                            + room.getRoomNumber() + ".");
        }
        if (isBedAllocated(room.getRoomNumber(), bedNumber)) {
            throw new HostelException(
                    "Bed " + bedNumber + " in room " + room.getRoomNumber() + " is already allocated.");
        }

        Allocation allocation = new Allocation(
                student.getId(), room.getRoomNumber(), bedNumber);
        allocationsByStudentId.put(student.getId(), allocation);
        return allocation;
    }

    public List<Student> getStudents() {
        return new ArrayList<>(studentsById.values());
    }

    public List<String> getAvailableBeds() {
        List<String> availableBeds = new ArrayList<>();
        for (Room room : rooms) {
            for (int bedNumber = 1; bedNumber <= room.getCapacity(); bedNumber++) {
                if (!isBedAllocated(room.getRoomNumber(), bedNumber)) {
                    availableBeds.add(room.getRoomNumber() + "-B" + bedNumber);
                }
            }
        }
        return availableBeds;
    }

    private Room findRoom(String roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber().equals(roomNumber)) {
                return room;
            }
        }
        return null;
    }

    private boolean isBedAllocated(String roomNumber, int bedNumber) {
        for (Allocation allocation : allocationsByStudentId.values()) {
            if (allocation.getRoomNumber().equals(roomNumber)
                    && allocation.getBedNumber() == bedNumber) {
                return true;
            }
        }
        return false;
    }

    private static String normalize(String value, String fieldName) throws HostelException {
        if (value == null || value.isBlank()) {
            throw new HostelException(fieldName + " must not be blank.");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
