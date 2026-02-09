package com.example.bookreservation.dto;

import jakarta.validation.constraints.*;

public record BookCreateUpdateDto(
    @NotBlank(message = "Title is required")
        @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
        String title,
    @NotBlank(message = "Author is required")
        @Size(min = 1, max = 255, message = "Author must be between 1 and 255 characters")
        String author,
    @NotBlank(message = "ISBN is required")
        @Pattern(regexp = "^(\\d{10}|\\d{13})$", message = "ISBN must be 10 or 13 digits")
        String isbn,
    @NotNull(message = "Available copies is required")
        @Min(value = 0, message = "Available copies cannot be negative")
        @Max(value = 1000, message = "Available copies cannot exceed 1000")
        Integer availableCopies) {}
