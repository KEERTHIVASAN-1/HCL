package com.hostelhub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComplaintCreateRequest(
        @NotBlank @Size(max = 120) String subject,
        @NotBlank @Size(max = 2000) String description
) {
}
