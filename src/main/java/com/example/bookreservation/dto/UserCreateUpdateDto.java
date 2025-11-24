package com.example.bookreservation.dto;

public record UserCreateUpdateDto(
        String username,
        String fullName,
        String role
) {}