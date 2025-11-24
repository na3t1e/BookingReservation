package com.example.bookreservation.repository;

import com.example.bookreservation.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserId(Long userId);

    @Query("""
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM Reservation r
        WHERE r.book.id = :bookId
          AND r.status <> 'CANCELLED'
          AND r.reservedFrom < :to
          AND r.reservedTo > :from
        """)
    boolean existsByBookIdAndPeriodOverlap(Long bookId, OffsetDateTime from, OffsetDateTime to);
}