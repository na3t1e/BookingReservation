package com.example.bookreservation.repository;

import com.example.bookreservation.model.Reservation;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

  List<Reservation> findByReaderId(Long readerId);

  Page<Reservation> findByReaderId(Long readerId, Pageable pageable);

  @Query(
      """
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM Reservation r
        WHERE r.book.id = :bookId
          AND r.status <> 'CANCELLED'
          AND r.reservedFrom < :to
          AND r.reservedTo > :from
        """)
  boolean existsByBookIdAndPeriodOverlap(
      @Param("bookId") Long bookId,
      @Param("from") OffsetDateTime from,
      @Param("to") OffsetDateTime to);

  @Query(
      """
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM Reservation r
        WHERE r.book.id = :bookId
          AND r.id <> :reservationId
          AND r.status <> 'CANCELLED'
          AND r.reservedFrom < :to
          AND r.reservedTo > :from
        """)
  boolean existsByBookIdAndPeriodOverlapExcludingReservation(
      @Param("bookId") Long bookId,
      @Param("reservationId") Long reservationId,
      @Param("from") OffsetDateTime from,
      @Param("to") OffsetDateTime to);
}
