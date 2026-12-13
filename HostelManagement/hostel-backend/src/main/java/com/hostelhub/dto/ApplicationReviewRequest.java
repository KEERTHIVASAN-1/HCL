package com.hostelhub.dto;

import com.hostelhub.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplicationReviewRequest(
        @NotNull ApplicationStatus status,
        @Size(max = 1000) String reviewNote
) {
}
