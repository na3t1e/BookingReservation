package com.example.bookreservation.service;

import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.dto.UserDto;
import com.example.bookreservation.model.ReservationStatus;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ReservationServiceIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("bookdb")
            .withUsername("postgres")
            .withPassword("password");

    @Autowired
    private UserService userService;
    @Autowired
    private BookService bookService;
    @Autowired
    private ReservationService reservationService;

    private static Long userId;
    private static Long bookId;

    @Test
    @Order(1)
    void createFixtures() {
        UserDto user = UserDto.builder().username("testuser").fullName("Test User").build();
        user = userService.create(user);
        userId = user.getId();

        BookDto book = BookDto.builder().title("Domain Driven").author("Eric Evans").availableCopies(1).build();
        book = bookService.create(book);
        bookId = book.getId();

        assertThat(book.getAvailableCopies()).isEqualTo(1);
    }

    @Test
    @Order(2)
    void reserveAndDecrementCopies() {
        ReservationDto dto = ReservationDto.builder()
                .userId(userId)
                .bookId(bookId)
                .reservedFrom(OffsetDateTime.now())
                .build();
        ReservationDto res = reservationService.create(dto);
        assertThat(res).isNotNull();
        assertThat(res.getStatus()).isEqualTo(ReservationStatus.CONFIRMED.name());

        BookDto book = bookService.getById(bookId);
        assertThat(book.getAvailableCopies()).isEqualTo(0);
    }

    @Test
    @Order(3)
    void cannotReserveWhenNoCopies() {
        ReservationDto dto = ReservationDto.builder().userId(userId).bookId(bookId).build();
        assertThatThrownBy(() -> reservationService.create(dto)).isInstanceOf(RuntimeException.class);
    }

    @Test
    @Order(4)
    void cancelReservationRestoresCopy() {
        List<ReservationDto> list = reservationService.findByUser(userId);
        assertThat(list).isNotEmpty();
        ReservationDto r = list.get(0);
        reservationService.cancel(r.getId());

        BookDto book = bookService.getById(bookId);
        assertThat(book.getAvailableCopies()).isEqualTo(1);
    }
}
