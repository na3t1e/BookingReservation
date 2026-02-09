package com.example.bookreservation.reservationservice.dto;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record ReservationCreateRequest(
    @NotNull Long readerId,
    @NotNull Long bookId,
    @NotNull OffsetDateTime reservedFrom,
    @NotNull OffsetDateTime reservedTo) {}

