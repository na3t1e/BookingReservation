package com.example.bookreservation.reservationservice.repository;

import com.example.bookreservation.reservationservice.model.ReservationEntity;
import java.time.OffsetDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {

  Page<ReservationEntity> findByReaderId(Long readerId, Pageable pageable);

  @Query(
      """
      select case when count(r) > 0 then true else false end
        from ReservationEntity r
       where r.bookId = :bookId
         and r.status <> com.example.bookreservation.reservationservice.model.ReservationStatus.CANCELLED
         and r.reservedFrom < :reservedTo
         and r.reservedTo > :reservedFrom
      """)
  boolean existsActiveOverlap(
      @Param("bookId") Long bookId,
      @Param("reservedFrom") OffsetDateTime reservedFrom,
      @Param("reservedTo") OffsetDateTime reservedTo);

  @Query(
      """
      select case when count(r) > 0 then true else false end
        from ReservationEntity r
       where r.bookId = :bookId
         and r.id <> :reservationId
         and r.status <> com.example.bookreservation.reservationservice.model.ReservationStatus.CANCELLED
         and r.reservedFrom < :reservedTo
         and r.reservedTo > :reservedFrom
      """)
  boolean existsActiveOverlapExcluding(
      @Param("bookId") Long bookId,
      @Param("reservationId") Long reservationId,
      @Param("reservedFrom") OffsetDateTime reservedFrom,
      @Param("reservedTo") OffsetDateTime reservedTo);
}

