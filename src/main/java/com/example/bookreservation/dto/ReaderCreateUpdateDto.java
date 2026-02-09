package com.example.bookreservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ReaderCreateUpdateDto(
    @NotBlank(message = "Username is required")
        @Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
        String username,
    @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 200, message = "Full name must be between 2 and 200 characters")
        String fullName,
    @Pattern(
            regexp = "(?i)ADMIN|LIBRARIAN|MEMBER",
            message = "Role must be one of: ADMIN, LIBRARIAN, MEMBER")
        String role) {}
