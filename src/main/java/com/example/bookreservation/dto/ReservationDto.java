package com.example.bookreservation.dto;

import java.time.OffsetDateTime;
import lombok.Builder;

@Builder(toBuilder = true)
public record ReservationDto(
    Long id,
    Long readerId,
    Long bookId,
    OffsetDateTime reservedFrom,
    OffsetDateTime reservedTo,
    String status) {}
