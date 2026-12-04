package com.hclhostel.day16;

import java.util.List;
import java.util.Optional;

public final class Day16Main {
    private static final List<Resident> RESIDENTS = List.of(
            new Resident("S01", "Asha", "A-101"),
            new Resident("S02", "Ravi", "B-201"),
            new Resident("S03", "Meena", "A-101"));

    private Day16Main() {
    }

    public static void main(String[] args) {
        String residentId = args.length > 0 ? args[0] : "S02";
        System.out.println("Day 16: Maven and IDE Debugging");
        System.out.println(findResident(residentId)
                .map(resident -> "Found: " + resident.name() + " in room " + resident.room())
                .orElse("Resident not found: " + residentId));
    }

    static Optional<Resident> findResident(String id) {
        return RESIDENTS.stream()
                .filter(resident -> resident.id().equalsIgnoreCase(id))
                .findFirst();
    }

    record Resident(String id, String name, String room) {
    }
}
