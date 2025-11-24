package com.example.bookreservation.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record UserDto(
     Long id,
     String username,
     String fullName,
     String role
){}
