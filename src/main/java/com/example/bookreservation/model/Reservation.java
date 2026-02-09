package com.example.bookreservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import lombok.Data;

@Entity
@Data
public class Reservation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reader_id", nullable = false)
  private Reader reader;

  @NotNull
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "book_id", nullable = false)
  private Book book;

  @NotNull
  @Column(name = "reserved_from", nullable = false)
  private OffsetDateTime reservedFrom;

  @NotNull
  @Column(name = "reserved_to", nullable = false)
  private OffsetDateTime reservedTo;

  @NotNull
  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ReservationStatus status;

  @Version private Long version;

  @AssertTrue(message = "Reservation end must be after reservation start")
  public boolean isValidPeriod() {
    if (reservedFrom == null || reservedTo == null) {
      return true;
    }
    return reservedTo.isAfter(reservedFrom);
  }
}
