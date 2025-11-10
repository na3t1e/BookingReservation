package com.example.bookreservation.dto;

import lombok.*;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ReservationDto {
    private Long id;
    private Long userId;
    private Long bookId;
    private OffsetDateTime reservedFrom;
    private OffsetDateTime reservedTo;
    private String status;
}
