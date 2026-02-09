package com.example.bookreservation.reservationservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

@Entity
@Table(name = "reservation")
public class ReservationEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotNull
  @Column(name = "reader_id", nullable = false)
  private Long readerId;

  @NotNull
  @Column(name = "book_id", nullable = false)
  private Long bookId;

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

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getReaderId() {
    return readerId;
  }

  public void setReaderId(Long readerId) {
    this.readerId = readerId;
  }

  public Long getBookId() {
    return bookId;
  }

  public void setBookId(Long bookId) {
    this.bookId = bookId;
  }

  public OffsetDateTime getReservedFrom() {
    return reservedFrom;
  }

  public void setReservedFrom(OffsetDateTime reservedFrom) {
    this.reservedFrom = reservedFrom;
  }

  public OffsetDateTime getReservedTo() {
    return reservedTo;
  }

  public void setReservedTo(OffsetDateTime reservedTo) {
    this.reservedTo = reservedTo;
  }

  public ReservationStatus getStatus() {
    return status;
  }

  public void setStatus(ReservationStatus status) {
    this.status = status;
  }

  public Long getVersion() {
    return version;
  }

  public void setVersion(Long version) {
    this.version = version;
  }
}

