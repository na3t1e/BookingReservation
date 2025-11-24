package com.example.bookreservation.service;

import com.example.bookreservation.dto.*;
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

    @Autowired private UserService userService;
    @Autowired private BookService bookService;
    @Autowired private ReservationService reservationService;

    private static Long userId;
    private static Long bookId;

    @Test
    @Order(1)
    void createFixtures() {
        // 1. Создаём пользователя
        UserDto createdUser = userService.create(
                UserDto.builder()
                        .username("testuser")
                        .fullName("Test User")
                        .role("MEMBER")
                        .build()
        );
        userId = createdUser.id();

        // 2. Создаём книгу — используем BookCreateUpdateDto!
        BookCreateUpdateDto bookInput = new BookCreateUpdateDto(
                "Domain-Driven Design",
                "Eric Evans",
                "978-0321125217",
                1
        );
        BookDto createdBook = bookService.create(bookInput);
        bookId = createdBook.id();

        assertThat(createdBook.availableCopies()).isEqualTo(1);
    }

    @Test
    @Order(2)
    void reserveAndDecrementCopies() {
        OffsetDateTime from = OffsetDateTime.now().plusDays(1);
        OffsetDateTime to = from.plusDays(7);

        ReservationCreateDto reservationRequest = new ReservationCreateDto(
                userId,
                bookId,
                from,
                to
        );

        ReservationDto reservation = reservationService.create(reservationRequest);

        assertThat(reservation).isNotNull();
        assertThat(reservation.status()).isIn("RESERVED", "CONFIRMED");

        BookDto bookAfter = bookService.getById(bookId);
        assertThat(bookAfter.availableCopies()).isZero();
    }

    @Test
    @Order(3)
    void cannotReserveWhenNoCopies() {
        ReservationCreateDto request = new ReservationCreateDto(
                userId,
                bookId,
                OffsetDateTime.now().plusDays(2),
                OffsetDateTime.now().plusDays(9)
        );

        assertThatThrownBy(() -> reservationService.create(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("No available copies")
                .hasMessageNotContaining("null");
    }

    @Test
    @Order(4)
    void cancelReservationRestoresCopy() {
        List<ReservationDto> userReservations = reservationService.findByUser(userId);
        assertThat(userReservations).isNotEmpty();

        ReservationDto reservation = userReservations.get(0);
        reservationService.cancel(reservation.id(), userId);

        BookDto bookAfterCancel = bookService.getById(bookId);
        assertThat(bookAfterCancel.availableCopies()).isEqualTo(1);
    }
}