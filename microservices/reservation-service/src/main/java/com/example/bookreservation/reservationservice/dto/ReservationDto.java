package com.example.bookreservation.reservationservice.dto;

import java.time.OffsetDateTime;

public record ReservationDto(
    Long id,
    Long readerId,
    Long bookId,
    OffsetDateTime reservedFrom,
    OffsetDateTime reservedTo,
    String status) {}

