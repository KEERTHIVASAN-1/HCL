package com.hclhostel.day28;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank @Size(max = 30) String studentNumber,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 255) String email
) {}
