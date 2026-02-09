package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.ReservationCreateDto;
import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.exception.BusinessException;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.model.Reader;
import com.example.bookreservation.model.Reservation;
import com.example.bookreservation.model.ReservationStatus;
import com.example.bookreservation.repository.ReservationRepository;
import com.example.bookreservation.service.BookService;
import com.example.bookreservation.service.ReaderService;
import com.example.bookreservation.service.ReservationService;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

  private final ReservationRepository reservationRepository;
  private final BookService bookService;
  private final ReaderService readerService;

  @Override
  @Transactional
  public ReservationDto create(ReservationCreateDto createDto) {
    OffsetDateTime from = createDto.reservedFrom();
    OffsetDateTime to = createDto.reservedTo();

    validatePeriod(from, to);

    Reader reader = readerService.getByIdEntity(createDto.readerId());
    Book book = bookService.getByIdEntity(createDto.bookId());

    ensureNoOverlap(book.getId(), null, from, to);
    ensureBookHasCopies(book);

    Reservation reservation = new Reservation();
    reservation.setReader(reader);
    reservation.setBook(book);
    reservation.setReservedFrom(from);
    reservation.setReservedTo(to);
    reservation.setStatus(ReservationStatus.RESERVED);

    bookService.decrementAvailableCopies(book.getId());
    return toDto(reservationRepository.save(reservation));
  }

  @Override
  @Transactional(readOnly = true)
  public ReservationDto getById(Long id) {
    return reservationRepository
        .findById(id)
        .map(this::toDto)
        .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));
  }

  @Override
  @Transactional(readOnly = true)
  public List<ReservationDto> findByReader(Long readerId, int page, int size) {
    readerService.getById(readerId);
    return reservationRepository
        .findByReaderId(readerId, PageRequest.of(page, Math.min(size, 50)))
        .stream()
        .map(this::toDto)
        .toList();
  }

  @Override
  @Transactional
  public ReservationDto update(Long id, ReservationCreateDto updateDto) {
    Reservation reservation =
        reservationRepository
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));

    if (reservation.getStatus() == ReservationStatus.CANCELLED) {
      throw new BusinessException("Cancelled reservation cannot be updated", 409);
    }

    OffsetDateTime from = updateDto.reservedFrom();
    OffsetDateTime to = updateDto.reservedTo();
    validatePeriod(from, to);

    Reader reader = readerService.getByIdEntity(updateDto.readerId());
    Book targetBook = bookService.getByIdEntity(updateDto.bookId());
    Book sourceBook = reservation.getBook();

    ensureNoOverlap(targetBook.getId(), reservation.getId(), from, to);

    if (!sourceBook.getId().equals(targetBook.getId())) {
      ensureBookHasCopies(targetBook);
      bookService.decrementAvailableCopies(targetBook.getId());
      bookService.incrementAvailableCopies(sourceBook.getId());
      reservation.setBook(targetBook);
    }

    reservation.setReader(reader);
    reservation.setReservedFrom(from);
    reservation.setReservedTo(to);

    return toDto(reservationRepository.save(reservation));
  }

  @Override
  @Transactional
  public void delete(Long reservationId, Long performedByReaderId) {
    Reservation reservation =
        reservationRepository
            .findById(reservationId)
            .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));

    ensureCanManageReservation(reservation, performedByReaderId);

    if (reservation.getStatus() != ReservationStatus.CANCELLED) {
      bookService.incrementAvailableCopies(reservation.getBook().getId());
    }

    reservationRepository.delete(reservation);
  }

  @Override
  @Transactional
  public void cancel(Long reservationId, Long performedByReaderId) {
    Reservation reservation =
        reservationRepository
            .findById(reservationId)
            .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));

    ensureCanManageReservation(reservation, performedByReaderId);

    if (reservation.getStatus() == ReservationStatus.CANCELLED) {
      return;
    }

    reservation.setStatus(ReservationStatus.CANCELLED);
    reservationRepository.save(reservation);
    bookService.incrementAvailableCopies(reservation.getBook().getId());
  }

  private void ensureCanManageReservation(Reservation reservation, Long performedByReaderId) {
    boolean isOwner = reservation.getReader().getId().equals(performedByReaderId);
    boolean isAdmin = readerService.isAdmin(performedByReaderId);

    if (!isOwner && !isAdmin) {
      throw new BusinessException("You can only cancel your own reservations", 403);
    }
  }

  private void validatePeriod(OffsetDateTime from, OffsetDateTime to) {
    if (to.isBefore(from)
        || to.isEqual(from)
        || from.isBefore(OffsetDateTime.now().minusMinutes(1))) {
      throw new BusinessException("Invalid reservation period", 400);
    }
  }

  private void ensureBookHasCopies(Book book) {
    if (book.getAvailableCopies() <= 0) {
      throw new BusinessException("No available copies", 409);
    }
  }

  private void ensureNoOverlap(
      Long bookId, Long currentReservationId, OffsetDateTime from, OffsetDateTime to) {
    boolean overlap =
        currentReservationId == null
            ? reservationRepository.existsByBookIdAndPeriodOverlap(bookId, from, to)
            : reservationRepository.existsByBookIdAndPeriodOverlapExcludingReservation(
                bookId, currentReservationId, from, to);

    if (overlap) {
      throw new BusinessException("Book is already reserved for this period", 409);
    }
  }

  private ReservationDto toDto(Reservation reservation) {
    return ReservationDto.builder()
        .id(reservation.getId())
        .readerId(reservation.getReader().getId())
        .bookId(reservation.getBook().getId())
        .reservedFrom(reservation.getReservedFrom())
        .reservedTo(reservation.getReservedTo())
        .status(reservation.getStatus().name())
        .build();
  }
}
