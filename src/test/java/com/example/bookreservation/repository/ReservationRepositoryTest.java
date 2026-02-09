package com.example.bookreservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bookreservation.BookReservationApplication;
import com.example.bookreservation.model.*;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = BookReservationApplication.class)
class ReservationRepositoryTest {

  @Autowired private ReservationRepository reservationRepository;

  @Autowired private BookRepository bookRepository;

  @Autowired private ReaderRepository readerRepository;

  @Test
  void findByReaderId_success() {
    Book book = new Book();
    book.setTitle("DDD");
    book.setAuthor("Eric Evans");
    book.setIsbn("9780321125217");
    book.setAvailableCopies(1);
    book = bookRepository.save(book);

    Reader reader = new Reader();
    reader.setUsername("reader1");
    reader.setPassword("pwd");
    reader.setRole(Role.MEMBER);
    reader.setFullName("Reader One");
    reader = readerRepository.save(reader);

    Reservation reservation = new Reservation();
    reservation.setBook(book);
    reservation.setReader(reader);
    reservation.setReservedFrom(OffsetDateTime.now());
    reservation.setReservedTo(OffsetDateTime.now().plusDays(3));
    reservation.setStatus(ReservationStatus.RESERVED);

    reservationRepository.save(reservation);

    List<Reservation> reservations = reservationRepository.findByReaderId(reader.getId());

    assertThat(reservations).hasSize(1);
  }

  @Test
  void existsByBookIdAndPeriodOverlap_true() {
    Book book = new Book();
    book.setTitle("Concurrency");
    book.setAuthor("Brian Goetz");
    book.setIsbn("9780321349606");
    book.setAvailableCopies(1);
    book = bookRepository.save(book);

    Reader reader = new Reader();
    reader.setUsername("reader2");
    reader.setPassword("pwd");
    reader.setRole(Role.ADMIN);
    reader.setFullName("Reader Two");
    reader = readerRepository.save(reader);

    OffsetDateTime from = OffsetDateTime.now();
    OffsetDateTime to = from.plusDays(5);

    Reservation reservation = new Reservation();
    reservation.setBook(book);
    reservation.setReader(reader);
    reservation.setReservedFrom(from.minusDays(1));
    reservation.setReservedTo(to.plusDays(1));
    reservation.setStatus(ReservationStatus.RESERVED);

    reservationRepository.save(reservation);

    boolean exists = reservationRepository.existsByBookIdAndPeriodOverlap(book.getId(), from, to);

    assertThat(exists).isTrue();
  }
}
