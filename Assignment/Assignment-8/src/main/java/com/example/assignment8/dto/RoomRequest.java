package com.example.assignment8.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoomRequest(
        @NotBlank @Size(max = 20) String roomNumber,
        @Min(1) int capacity
) {
}
