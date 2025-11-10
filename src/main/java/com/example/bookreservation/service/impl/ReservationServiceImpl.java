package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.mapper.ReservationMapper;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.model.Reservation;
import com.example.bookreservation.model.ReservationStatus;
import com.example.bookreservation.model.User;
import com.example.bookreservation.repository.BookRepository;
import com.example.bookreservation.repository.ReservationRepository;
import com.example.bookreservation.repository.UserRepository;
import com.example.bookreservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final ReservationMapper mapper;

    @Override
    @Transactional
    public ReservationDto create(ReservationDto dto) {
        User user = userRepository.findById(dto.getUserId()).orElseThrow(() -> new NotFoundException("User not found"));
        Book book = bookRepository.findById(dto.getBookId()).orElseThrow(() -> new NotFoundException("Book not found"));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        Reservation r = Reservation.builder()
                .user(user)
                .book(book)
                .reservedFrom(dto.getReservedFrom() == null ? OffsetDateTime.now() : dto.getReservedFrom())
                .reservedTo(dto.getReservedTo())
                .status(ReservationStatus.CONFIRMED)
                .build();

        r = reservationRepository.save(r);
        return mapper.toDto(r);
    }

    @Override
    public ReservationDto getById(Long id) {
        return reservationRepository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("Reservation not found"));
    }

    @Override
    public List<ReservationDto> findByUser(Long userId) {
        return reservationRepository.findByUserId(userId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        Reservation r = reservationRepository.findById(id).orElseThrow(() -> new NotFoundException("Reservation not found"));
        if (r.getStatus() == ReservationStatus.CANCELLED) return;
        r.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(r);

        Book b = r.getBook();
        b.setAvailableCopies(b.getAvailableCopies() + 1);
        bookRepository.save(b);
    }
}
