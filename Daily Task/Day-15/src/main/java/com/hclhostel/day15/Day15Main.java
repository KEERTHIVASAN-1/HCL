package com.hclhostel.day15;

import java.util.List;
import java.util.Map;

public final class Day15Main {

    private Day15Main() {
    }

    public static void main(String[] args) {
        List<Resident> residents = List.of(
                new Resident("  Asha  ", "A-101"),
                new Resident("   ", "A-101"),
                new Resident("Ravi", "B-201"),
                new Resident("Mina", "C-301"));
        Map<String, Integer> roomBeds = Map.of("A-101", 2, "B-201", 1);

        System.out.println("Day 15: Hostel Resident List");
        System.out.println("-".repeat(30));
        System.out.println("Beds in A-101: " + roomBeds.get("A-101"));

        List<String> assignedNames = residents.stream()
                .filter(resident -> roomBeds.getOrDefault(resident.room(), 0) > 0)
                .map(resident -> resident.name().strip())
                .filter(name -> !name.isBlank())
                .sorted()
                .toList();

        List<String> expectedNames = List.of("Asha", "Ravi");
        if (!assignedNames.equals(expectedNames)) {
            throw new IllegalStateException("Unexpected resident list: " + assignedNames);
        }

        System.out.println("Assigned residents: " + assignedNames);
        System.out.println("Pipeline check: passed");
    }

    private record Resident(String name, String room) {
    }
}
