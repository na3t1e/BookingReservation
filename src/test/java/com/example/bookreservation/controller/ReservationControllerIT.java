package com.example.bookreservation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bookreservation.base.BaseIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class ReservationControllerIT extends BaseIntegrationTest {
  private static final AtomicLong ISBN_SEQUENCE = new AtomicLong(9790000000000L);

  @Test
  void createReservation_shouldReturn201AndThenGetById() throws Exception {
    Long readerId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(2);
    OffsetDateTime from = OffsetDateTime.now().plusDays(1).withNano(0);
    OffsetDateTime to = from.plusDays(2);

    Long reservationId = createReservationAndReturnId(readerId, bookId, from, to);

    mvc.perform(get("/api/reservations/{id}", reservationId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(reservationId))
        .andExpect(jsonPath("$.readerId").value(readerId))
        .andExpect(jsonPath("$.bookId").value(bookId))
        .andExpect(jsonPath("$.status").value("RESERVED"));
  }

  @Test
  void getReservation_notFound_shouldReturn404() throws Exception {
    mvc.perform(get("/api/reservations/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void createReservation_missingFields_shouldReturn400() throws Exception {
    mvc.perform(
            post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": null,
                                  "bookId": null
                                }
                                """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Validation failed"))
        .andExpect(jsonPath("$.errors").exists());
  }

  @Test
  void createReservation_invalidPeriod_shouldReturn400() throws Exception {
    Long readerId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(1);

    OffsetDateTime from = OffsetDateTime.now().plusDays(3).withNano(0);
    OffsetDateTime to = from.minusDays(1);

    mvc.perform(
            post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": %d,
                                  "bookId": %d,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                        .formatted(readerId, bookId, from, to)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Validation failed"))
        .andExpect(jsonPath("$.errors").exists());
  }

  @Test
  void createReservation_readerNotFound_shouldReturn404() throws Exception {
    Long bookId = createBookAndReturnId(1);
    OffsetDateTime from = OffsetDateTime.now().plusDays(1).withNano(0);
    OffsetDateTime to = from.plusDays(1);

    mvc.perform(
            post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": 999999,
                                  "bookId": %d,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                        .formatted(bookId, from, to)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void createReservation_bookNotFound_shouldReturn404() throws Exception {
    Long readerId = createReaderAndReturnId("MEMBER");
    OffsetDateTime from = OffsetDateTime.now().plusDays(1).withNano(0);
    OffsetDateTime to = from.plusDays(1);

    mvc.perform(
            post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": %d,
                                  "bookId": 999999,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                        .formatted(readerId, from, to)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void createReservation_overlap_shouldReturn409() throws Exception {
    Long reader1 = createReaderAndReturnId("MEMBER");
    Long reader2 = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(5);

    OffsetDateTime from = OffsetDateTime.now().plusDays(2).withNano(0);
    OffsetDateTime to = from.plusDays(2);
    createReservationAndReturnId(reader1, bookId, from, to);

    mvc.perform(
            post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": %d,
                                  "bookId": %d,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                        .formatted(reader2, bookId, from.plusHours(1), to.plusHours(1))))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error").value("Book is already reserved for this period"));
  }

  @Test
  void createReservation_noCopies_shouldReturn409() throws Exception {
    Long readerId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(0);
    OffsetDateTime from = OffsetDateTime.now().plusDays(1).withNano(0);
    OffsetDateTime to = from.plusDays(1);

    mvc.perform(
            post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": %d,
                                  "bookId": %d,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                        .formatted(readerId, bookId, from, to)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error").value("No available copies"));
  }

  @Test
  void byReader_shouldReturnReservations() throws Exception {
    Long readerId = createReaderAndReturnId("MEMBER");
    Long book1 = createBookAndReturnId(3);
    Long book2 = createBookAndReturnId(3);

    OffsetDateTime from = OffsetDateTime.now().plusDays(1).withNano(0);
    createReservationAndReturnId(readerId, book1, from, from.plusDays(1));
    createReservationAndReturnId(readerId, book2, from.plusDays(2), from.plusDays(3));

    mvc.perform(get("/api/reservations/by-reader/{readerId}", readerId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].readerId").value(readerId));
  }

  @Test
  void byReader_notFound_shouldReturn404() throws Exception {
    mvc.perform(get("/api/reservations/by-reader/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void updateReservation_shouldReturn200() throws Exception {
    Long readerId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(2);
    OffsetDateTime from = OffsetDateTime.now().plusDays(2).withNano(0);
    OffsetDateTime to = from.plusDays(2);
    Long reservationId = createReservationAndReturnId(readerId, bookId, from, to);

    OffsetDateTime newFrom = from.plusDays(3);
    OffsetDateTime newTo = newFrom.plusDays(2);

    mvc.perform(
            put("/api/reservations/{id}", reservationId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": %d,
                                  "bookId": %d,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                        .formatted(readerId, bookId, newFrom, newTo)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(reservationId))
        .andExpect(jsonPath("$.readerId").value(readerId))
        .andExpect(jsonPath("$.bookId").value(bookId));
  }

  @Test
  void deleteReservation_byOwner_shouldReturn204AndThen404() throws Exception {
    Long ownerId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(1);
    OffsetDateTime from = OffsetDateTime.now().plusDays(7).withNano(0);
    OffsetDateTime to = from.plusDays(1);
    Long reservationId = createReservationAndReturnId(ownerId, bookId, from, to);

    mvc.perform(
            delete("/api/reservations/{id}", reservationId).param("readerId", ownerId.toString()))
        .andExpect(status().isNoContent());

    mvc.perform(get("/api/reservations/{id}", reservationId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void deleteReservation_forbidden_shouldReturn403() throws Exception {
    Long ownerId = createReaderAndReturnId("MEMBER");
    Long anotherReaderId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(1);
    OffsetDateTime from = OffsetDateTime.now().plusDays(8).withNano(0);
    OffsetDateTime to = from.plusDays(1);
    Long reservationId = createReservationAndReturnId(ownerId, bookId, from, to);

    mvc.perform(
            delete("/api/reservations/{id}", reservationId)
                .param("readerId", anotherReaderId.toString()))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("You can only cancel your own reservations"));
  }

  @Test
  void cancelReservation_byOwner_shouldReturn204AndAllowReReserve() throws Exception {
    Long ownerId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(1);
    OffsetDateTime from = OffsetDateTime.now().plusDays(3).withNano(0);
    OffsetDateTime to = from.plusDays(2);

    Long reservationId = createReservationAndReturnId(ownerId, bookId, from, to);

    mvc.perform(
            post("/api/reservations/{id}/cancel", reservationId)
                .param("readerId", ownerId.toString()))
        .andExpect(status().isNoContent());

    // Check both branches: CANCELLED reservations do not conflict and copies are restored.
    mvc.perform(
            post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "readerId": %d,
                                  "bookId": %d,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                        .formatted(ownerId, bookId, from, to)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("RESERVED"));
  }

  @Test
  void cancelReservation_alreadyCancelled_shouldReturn204() throws Exception {
    Long ownerId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(2);
    OffsetDateTime from = OffsetDateTime.now().plusDays(4).withNano(0);
    OffsetDateTime to = from.plusDays(1);
    Long reservationId = createReservationAndReturnId(ownerId, bookId, from, to);

    mvc.perform(
            post("/api/reservations/{id}/cancel", reservationId)
                .param("readerId", ownerId.toString()))
        .andExpect(status().isNoContent());

    mvc.perform(
            post("/api/reservations/{id}/cancel", reservationId)
                .param("readerId", ownerId.toString()))
        .andExpect(status().isNoContent());
  }

  @Test
  void cancelReservation_forbiddenForAnotherReader_shouldReturn403() throws Exception {
    Long ownerId = createReaderAndReturnId("MEMBER");
    Long anotherReaderId = createReaderAndReturnId("MEMBER");
    Long bookId = createBookAndReturnId(2);
    OffsetDateTime from = OffsetDateTime.now().plusDays(5).withNano(0);
    OffsetDateTime to = from.plusDays(1);
    Long reservationId = createReservationAndReturnId(ownerId, bookId, from, to);

    mvc.perform(
            post("/api/reservations/{id}/cancel", reservationId)
                .param("readerId", anotherReaderId.toString()))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("You can only cancel your own reservations"));
  }

  @Test
  void cancelReservation_byAdmin_shouldReturn204() throws Exception {
    Long ownerId = createReaderAndReturnId("MEMBER");
    Long adminId = createReaderAndReturnId("ADMIN");
    Long bookId = createBookAndReturnId(2);
    OffsetDateTime from = OffsetDateTime.now().plusDays(6).withNano(0);
    OffsetDateTime to = from.plusDays(1);
    Long reservationId = createReservationAndReturnId(ownerId, bookId, from, to);

    mvc.perform(
            post("/api/reservations/{id}/cancel", reservationId)
                .param("readerId", adminId.toString()))
        .andExpect(status().isNoContent());
  }

  @Test
  void cancelReservation_notFound_shouldReturn404() throws Exception {
    Long actorId = createReaderAndReturnId("MEMBER");

    mvc.perform(post("/api/reservations/999999/cancel").param("readerId", actorId.toString()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  private Long createReaderAndReturnId(String role) throws Exception {
    MvcResult result =
        mvc.perform(
                post("/api/readers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                                {
                                  "username": "%s",
                                  "fullName": "Reader %s",
                                  "role": "%s"
                                }
                                """
                            .formatted(uniqueUsername(), UUID.randomUUID(), role)))
            .andExpect(status().isCreated())
            .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    return body.get("id").asLong();
  }

  private Long createBookAndReturnId(int availableCopies) throws Exception {
    MvcResult result =
        mvc.perform(
                post("/api/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                                {
                                  "title": "Book %s",
                                  "author": "Author %s",
                                  "isbn": "%s",
                                  "availableCopies": %d
                                }
                                """
                            .formatted(
                                UUID.randomUUID(),
                                UUID.randomUUID(),
                                uniqueIsbn(),
                                availableCopies)))
            .andExpect(status().isCreated())
            .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    return body.get("id").asLong();
  }

  private Long createReservationAndReturnId(
      Long readerId, Long bookId, OffsetDateTime reservedFrom, OffsetDateTime reservedTo)
      throws Exception {
    MvcResult result =
        mvc.perform(
                post("/api/reservations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                                {
                                  "readerId": %d,
                                  "bookId": %d,
                                  "reservedFrom": "%s",
                                  "reservedTo": "%s"
                                }
                                """
                            .formatted(readerId, bookId, reservedFrom, reservedTo)))
            .andExpect(status().isCreated())
            .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    return body.get("id").asLong();
  }

  private String uniqueUsername() {
    return "reader_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
  }

  private String uniqueIsbn() {
    return Long.toString(ISBN_SEQUENCE.incrementAndGet());
  }
}
