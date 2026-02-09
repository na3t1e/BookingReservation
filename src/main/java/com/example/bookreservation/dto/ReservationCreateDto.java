package com.example.bookreservation.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record ReservationCreateDto(
    @NotNull(message = "Reader id is required") Long readerId,
    @NotNull(message = "Book id is required") Long bookId,
    @NotNull(message = "Reservation start is required")
        @FutureOrPresent(message = "Reservation start must be in the present or future")
        OffsetDateTime reservedFrom,
    @NotNull(message = "Reservation end is required")
        @FutureOrPresent(message = "Reservation end must be in the present or future")
        OffsetDateTime reservedTo) {
  @AssertTrue(message = "Reservation end must be after reservation start")
  public boolean isValidPeriod() {
    if (reservedFrom == null || reservedTo == null) {
      return true;
    }
    return reservedTo.isAfter(reservedFrom);
  }
}
