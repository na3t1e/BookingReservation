package com.example.bookreservation.readerservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReaderCreateRequest(
    @NotBlank @Size(min = 3, max = 100) String username,
    @Size(min = 8, max = 200) String password,
    @NotBlank @Size(min = 2, max = 200) String fullName,
    String role) {}

