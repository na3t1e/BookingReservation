package com.example.bookreservation.dto;

import lombok.Builder;

import java.time.OffsetDateTime;

@Builder(toBuilder = true)
public record ReservationDto(
        Long id,
        Long userId,
        Long bookId,
        OffsetDateTime reservedFrom,
        OffsetDateTime reservedTo,
        String status
) {}