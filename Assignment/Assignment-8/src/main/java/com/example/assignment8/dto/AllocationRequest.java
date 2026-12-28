package com.example.assignment8.dto;

import jakarta.validation.constraints.Min;

public record AllocationRequest(
        @Min(1) int beds
) {
}
