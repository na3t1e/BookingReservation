package com.example.bookreservation.reservationservice.service;

import com.example.bookreservation.reservationservice.dto.ReservationCreateRequest;
import com.example.bookreservation.reservationservice.dto.ReservationDto;
import com.example.bookreservation.reservationservice.exception.BusinessException;
import com.example.bookreservation.reservationservice.exception.NotFoundException;
import com.example.bookreservation.reservationservice.gateway.CatalogGateway;
import com.example.bookreservation.reservationservice.gateway.ReaderGateway;
import com.example.bookreservation.reservationservice.model.ReservationEntity;
import com.example.bookreservation.reservationservice.model.ReservationStatus;
import com.example.bookreservation.reservationservice.repository.ReservationRepository;
import java.time.OffsetDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

  private final ReservationRepository reservationRepository;
  private final ReaderGateway readerGateway;
  private final CatalogGateway catalogGateway;

  public ReservationService(
      ReservationRepository reservationRepository,
      ReaderGateway readerGateway,
      CatalogGateway catalogGateway) {
    this.reservationRepository = reservationRepository;
    this.readerGateway = readerGateway;
    this.catalogGateway = catalogGateway;
  }

  @Transactional
  public ReservationDto create(ReservationCreateRequest request) {
    validatePeriod(request.reservedFrom(), request.reservedTo());
    readerGateway.getReader(request.readerId());
    catalogGateway.getAvailability(request.bookId());

    if (reservationRepository.existsActiveOverlap(
        request.bookId(), request.reservedFrom(), request.reservedTo())) {
      throw new BusinessException("Book is already reserved for this period", HttpStatus.CONFLICT);
    }

    catalogGateway.reserveCopy(request.bookId());

    try {
      ReservationEntity entity = new ReservationEntity();
      entity.setReaderId(request.readerId());
      entity.setBookId(request.bookId());
      entity.setReservedFrom(request.reservedFrom());
      entity.setReservedTo(request.reservedTo());
      entity.setStatus(ReservationStatus.RESERVED);
      return toDto(reservationRepository.save(entity));
    } catch (RuntimeException ex) {
      catalogGateway.releaseCopy(request.bookId());
      throw ex;
    }
  }

  @Transactional(readOnly = true)
  public ReservationDto getById(Long id) {
    return reservationRepository
        .findById(id)
        .map(this::toDto)
        .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));
  }

  @Transactional(readOnly = true)
  public Page<ReservationDto> findByReader(Long readerId, int page, int size) {
    readerGateway.getReader(readerId);
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), 50);
    return reservationRepository.findByReaderId(readerId, PageRequest.of(safePage, safeSize)).map(this::toDto);
  }

  @Transactional
  public ReservationDto update(Long id, ReservationCreateRequest request) {
    validatePeriod(request.reservedFrom(), request.reservedTo());
    readerGateway.getReader(request.readerId());

    ReservationEntity entity =
        reservationRepository
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));

    if (entity.getStatus() == ReservationStatus.CANCELLED) {
      throw new BusinessException("Cancelled reservation cannot be updated", HttpStatus.CONFLICT);
    }

    if (reservationRepository.existsActiveOverlapExcluding(
        request.bookId(), id, request.reservedFrom(), request.reservedTo())) {
      throw new BusinessException("Book is already reserved for this period", HttpStatus.CONFLICT);
    }

    Long oldBookId = entity.getBookId();
    Long newBookId = request.bookId();
    boolean bookChanged = !oldBookId.equals(newBookId);

    if (bookChanged) {
      catalogGateway.reserveCopy(newBookId);
    }

    try {
      entity.setReaderId(request.readerId());
      entity.setBookId(newBookId);
      entity.setReservedFrom(request.reservedFrom());
      entity.setReservedTo(request.reservedTo());

      ReservationDto updated = toDto(reservationRepository.save(entity));

      if (bookChanged) {
        catalogGateway.releaseCopy(oldBookId);
      }

      return updated;
    } catch (RuntimeException ex) {
      if (bookChanged) {
        catalogGateway.releaseCopy(newBookId);
      }
      throw ex;
    }
  }

  @Transactional
  public void cancel(Long id, Long performedByReaderId) {
    ReservationEntity entity =
        reservationRepository
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));

    ensureCanManageReservation(entity, performedByReaderId);

    if (entity.getStatus() == ReservationStatus.CANCELLED) {
      return;
    }

    entity.setStatus(ReservationStatus.CANCELLED);
    reservationRepository.save(entity);
    catalogGateway.releaseCopy(entity.getBookId());
  }

  @Transactional
  public void delete(Long id, Long performedByReaderId) {
    ReservationEntity entity =
        reservationRepository
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));

    ensureCanManageReservation(entity, performedByReaderId);

    boolean shouldRelease = entity.getStatus() != ReservationStatus.CANCELLED;
    reservationRepository.delete(entity);

    if (shouldRelease) {
      catalogGateway.releaseCopy(entity.getBookId());
    }
  }

  private void ensureCanManageReservation(ReservationEntity reservation, Long performedByReaderId) {
    boolean owner = reservation.getReaderId().equals(performedByReaderId);
    boolean admin = readerGateway.isAdmin(performedByReaderId);
    if (!owner && !admin) {
      throw new BusinessException("You can only manage your own reservations", HttpStatus.FORBIDDEN);
    }
  }

  private void validatePeriod(OffsetDateTime from, OffsetDateTime to) {
    if (!to.isAfter(from) || from.isBefore(OffsetDateTime.now().minusMinutes(1))) {
      throw new BusinessException("Invalid reservation period", HttpStatus.BAD_REQUEST);
    }
  }

  private ReservationDto toDto(ReservationEntity entity) {
    return new ReservationDto(
        entity.getId(),
        entity.getReaderId(),
        entity.getBookId(),
        entity.getReservedFrom(),
        entity.getReservedTo(),
        entity.getStatus().name());
  }
}

