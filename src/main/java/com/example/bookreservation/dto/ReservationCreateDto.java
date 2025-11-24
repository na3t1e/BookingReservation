package com.example.bookreservation.dto;

import java.time.OffsetDateTime;

public record ReservationCreateDto(
        Long userId,
        Long bookId,
        OffsetDateTime reservedFrom,
        OffsetDateTime reservedTo
) {}