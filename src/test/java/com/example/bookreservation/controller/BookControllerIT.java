package com.example.bookreservation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bookreservation.base.BaseIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class BookControllerIT extends BaseIntegrationTest {
  private static final AtomicLong ISBN_SEQUENCE = new AtomicLong(9780000000000L);

  @Test
  void createBook_shouldReturn201AndBody() throws Exception {
    String title = "Book " + UUID.randomUUID();
    String isbn = uniqueIsbn();

    mvc.perform(
            post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "title": "%s",
                                  "author": "Author A",
                                  "isbn": "%s",
                                  "availableCopies": 3
                                }
                                """
                        .formatted(title, isbn)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.title").value(title))
        .andExpect(jsonPath("$.author").value("Author A"))
        .andExpect(jsonPath("$.isbn").value(isbn))
        .andExpect(jsonPath("$.availableCopies").value(3));
  }

  @Test
  void createBook_invalid_shouldReturn400() throws Exception {
    mvc.perform(
            post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "title": "",
                                  "author": "",
                                  "isbn": "123",
                                  "availableCopies": -1
                                }
                                """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Validation failed"))
        .andExpect(jsonPath("$.errors").exists());
  }

  @Test
  void findAll_withTitleFilter_shouldReturnMatchingBooksAndHeader() throws Exception {
    String uniqueTitle = "Domain-Driven " + UUID.randomUUID();
    createBookAndReturnId(uniqueTitle, 2);

    mvc.perform(
            get("/api/books").param("title", uniqueTitle).param("page", "0").param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(header().exists("X-Total-Count"))
        .andExpect(jsonPath("$[0].title").value(uniqueTitle));
  }

  @Test
  void findAllScroll_shouldReturnSliceWithoutTotalCountHeader() throws Exception {
    createBookAndReturnId("Scroll " + UUID.randomUUID(), 1);

    mvc.perform(get("/api/books/scroll").param("page", "0").param("size", "20"))
        .andExpect(status().isOk())
        .andExpect(header().doesNotExist("X-Total-Count"))
        .andExpect(header().exists("X-Has-Next"))
        .andExpect(jsonPath("$").isArray());
  }

  @Test
  void getById_notFound_shouldReturn404() throws Exception {
    mvc.perform(get("/api/books/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void updateBook_shouldReturnUpdatedPayload() throws Exception {
    Long id = createBookAndReturnId("Before " + UUID.randomUUID(), 1);
    String updatedIsbn = uniqueIsbn();

    mvc.perform(
            put("/api/books/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "title": "After Update",
                                  "author": "Author B",
                                  "isbn": "%s",
                                  "availableCopies": 7
                                }
                                """
                        .formatted(updatedIsbn)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.title").value("After Update"))
        .andExpect(jsonPath("$.author").value("Author B"))
        .andExpect(jsonPath("$.isbn").value(updatedIsbn))
        .andExpect(jsonPath("$.availableCopies").value(7));
  }

  @Test
  void updateBook_notFound_shouldReturn404() throws Exception {
    mvc.perform(
            put("/api/books/888888")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "title": "No Book",
                                  "author": "Author C",
                                  "isbn": "9780134685991",
                                  "availableCopies": 1
                                }
                                """))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void deleteBook_shouldReturn204AndThen404OnGet() throws Exception {
    Long id = createBookAndReturnId("To delete " + UUID.randomUUID(), 1);

    mvc.perform(delete("/api/books/{id}", id)).andExpect(status().isNoContent());

    mvc.perform(get("/api/books/{id}", id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void deleteBook_notFound_shouldReturn404() throws Exception {
    mvc.perform(delete("/api/books/777777"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  private Long createBookAndReturnId(String title, int copies) throws Exception {
    MvcResult result =
        mvc.perform(
                post("/api/books")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                                {
                                  "title": "%s",
                                  "author": "Author Seed",
                                  "isbn": "%s",
                                  "availableCopies": %d
                                }
                                """
                            .formatted(title, uniqueIsbn(), copies)))
            .andExpect(status().isCreated())
            .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    return body.get("id").asLong();
  }

  private String uniqueIsbn() {
    return Long.toString(ISBN_SEQUENCE.incrementAndGet());
  }
}
