package com.hclhostel.day26;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank(message = "Title must not be blank")
        @Size(max = 80, message = "Title must be at most 80 characters")
        String title,
        @Size(max = 300, message = "Description must be at most 300 characters")
        String description) {
}
