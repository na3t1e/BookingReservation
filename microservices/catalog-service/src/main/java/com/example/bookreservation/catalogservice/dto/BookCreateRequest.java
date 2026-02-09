package com.example.bookreservation.catalogservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record BookCreateRequest(
    @NotBlank @Size(max = 255) String title,
    @NotBlank @Size(max = 255) String author,
    @NotBlank @Pattern(regexp = "^(\\d{10}|\\d{13})$") String isbn,
    @NotNull @PositiveOrZero Integer availableCopies) {}

