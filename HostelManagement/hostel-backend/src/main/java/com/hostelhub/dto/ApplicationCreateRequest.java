package com.hostelhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplicationCreateRequest(
        Long preferredBlockId,
        @NotBlank @Size(max = 1000) String reason
) {
}
