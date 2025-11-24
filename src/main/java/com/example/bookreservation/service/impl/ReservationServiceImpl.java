package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.ReservationCreateDto;
import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.exception.BusinessException;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.model.Reservation;
import com.example.bookreservation.model.ReservationStatus;
import com.example.bookreservation.model.User;
import com.example.bookreservation.repository.ReservationRepository;
import com.example.bookreservation.service.BookService;
import com.example.bookreservation.service.ReservationService;
import com.example.bookreservation.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookService bookService;
    private final UserService userService;

    @Override
    @Transactional
    public ReservationDto create(ReservationCreateDto createDto) {
        OffsetDateTime from = createDto.reservedFrom();
        OffsetDateTime to = createDto.reservedTo();

        if (to.isBefore(from) || from.isBefore(OffsetDateTime.now().minusMinutes(1))) {
            throw new BusinessException("Invalid reservation period", 400);
        }

        User user = userService.getByIdEntity(createDto.userId());
        Book book = bookService.getByIdEntity(createDto.bookId());

        boolean overlap = reservationRepository.existsByBookIdAndPeriodOverlap(
                book.getId(), from, to);
        if (overlap) {
            throw new BusinessException("Book is already reserved for this period", 409);
        }

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("No available copies", 409);
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setReservedFrom(from);
        reservation.setReservedTo(to);
        reservation.setStatus(ReservationStatus.RESERVED);

        bookService.decrementAvailableCopies(book.getId());

        Reservation saved = reservationRepository.save(reservation);
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationDto getById(Long id) {
        return reservationRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Reservation not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDto> findByUser(Long userId) {
        userService.getById(userId); // проверка существования
        return reservationRepository.findByUserId(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void cancel(Long reservationId, Long performedByUserId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));

        boolean isOwner = reservation.getUser().getId().equals(performedByUserId);
        boolean isAdmin = userService.isAdmin(performedByUserId);

        if (!isOwner && !isAdmin) {
            throw new BusinessException("You can only cancel your own reservations", 403);
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            return;
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        bookService.incrementAvailableCopies(reservation.getBook().getId());
    }

    private ReservationDto toDto(Reservation r) {
        return ReservationDto.builder()
                .id(r.getId())
                .userId(r.getUser().getId())
                .bookId(r.getBook().getId())
                .reservedFrom(r.getReservedFrom())
                .reservedTo(r.getReservedTo())
                .status(r.getStatus().name())
                .build();
    }
}