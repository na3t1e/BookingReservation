package com.example.bookreservation.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.bookreservation.dto.ReservationCreateDto;
import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.model.Reader;
import com.example.bookreservation.model.Reservation;
import com.example.bookreservation.model.ReservationStatus;
import com.example.bookreservation.repository.ReservationRepository;
import com.example.bookreservation.service.impl.ReservationServiceImpl;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ReservationServiceTest {

  private ReservationRepository reservationRepository;
  private BookService bookService;
  private ReaderService readerService;
  private ReservationServiceImpl reservationService;

  @BeforeEach
  void setUp() {
    reservationRepository = Mockito.mock(ReservationRepository.class);
    bookService = Mockito.mock(BookService.class);
    readerService = Mockito.mock(ReaderService.class);

    reservationService =
        new ReservationServiceImpl(reservationRepository, bookService, readerService);
  }

  @Test
  void createReservation_success() {
    OffsetDateTime from = OffsetDateTime.now().plusDays(1);
    OffsetDateTime to = OffsetDateTime.now().plusDays(5);

    ReservationCreateDto dto = new ReservationCreateDto(1L, 1L, from, to);

    Reader reader = new Reader();
    reader.setId(1L);

    Book book = new Book();
    book.setId(1L);
    book.setAvailableCopies(3);

    when(readerService.getByIdEntity(1L)).thenReturn(reader);
    when(bookService.getByIdEntity(1L)).thenReturn(book);
    when(reservationRepository.existsByBookIdAndPeriodOverlap(book.getId(), from, to))
        .thenReturn(false);
    when(reservationRepository.save(any(Reservation.class)))
        .thenAnswer(
            invocation -> {
              Reservation r = invocation.getArgument(0);
              r.setId(100L);
              return r;
            });

    ReservationDto res = reservationService.create(dto);

    assertNotNull(res.id());
    assertEquals(1L, res.bookId());
    assertEquals(1L, res.readerId());

    verify(reservationRepository, times(1)).save(any(Reservation.class));
    verify(bookService, times(1)).decrementAvailableCopies(book.getId());
  }

  @Test
  void getById_success() {
    Reservation reservation = new Reservation();
    reservation.setId(100L);
    reservation.setReader(
        new Reader() {
          {
            setId(1L);
          }
        });
    reservation.setBook(
        new Book() {
          {
            setId(1L);
          }
        });
    reservation.setReservedFrom(OffsetDateTime.now());
    reservation.setReservedTo(OffsetDateTime.now().plusDays(3));
    reservation.setStatus(ReservationStatus.RESERVED);

    when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

    ReservationDto res = reservationService.getById(100L);

    assertEquals(100L, res.id());
    assertEquals(1L, res.bookId());
    assertEquals(1L, res.readerId());
  }
}
