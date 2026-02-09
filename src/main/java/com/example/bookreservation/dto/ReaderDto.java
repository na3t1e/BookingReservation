package com.example.bookreservation.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record ReaderDto(Long id, String username, String fullName, String role) {}
