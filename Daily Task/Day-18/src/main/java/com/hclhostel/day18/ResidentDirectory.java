package com.hclhostel.day18;

import java.util.List;

public final class ResidentDirectory {
    private final List<Resident> residents;

    public ResidentDirectory(List<Resident> residents) {
        this.residents = List.copyOf(residents);
    }

    public Resident findResident(String residentId) {
        if (residentId == null || residentId.isBlank()) {
            throw new IllegalArgumentException("Resident ID must not be blank");
        }

        Resident firstMatch = residents.stream()
                .filter(resident -> resident.id().equalsIgnoreCase(residentId.strip()))
                .findFirst()
                .orElse(null);

        if (firstMatch == null) {
            throw new IllegalArgumentException("Resident not found: " + residentId.strip());
        }
        return firstMatch;
    }

    public Resident findResidentDefective(String residentId) {
        return residents.stream()
                .filter(resident -> resident.id().equalsIgnoreCase(residentId.strip()))
                .findFirst()
                .orElseThrow();
    }

    public record Resident(String id, String name, String room) {
    }
}
