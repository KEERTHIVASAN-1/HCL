package com.hostelhub.assignment6.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record StudentPatchRequest(
        @Size(max = 30) String studentNumber,
        @Size(max = 120) String name,
        @Email @Size(max = 255) String email,
        @Size(max = 30) String phone,
        @Size(max = 100) String department,
        @Min(1) Integer yearOfStudy
) {
}
