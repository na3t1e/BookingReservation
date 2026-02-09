package com.example.bookreservation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bookreservation.base.BaseIntegrationTest;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class ReaderControllerIT extends BaseIntegrationTest {

  @Test
  void createReader_shouldReturn201() throws Exception {
    String username = uniqueUsername();

    mvc.perform(
            post("/api/readers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "username": "%s",
                                  "fullName": "John Doe",
                                  "role": "LIBRARIAN"
                                }
                                """
                        .formatted(username)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.username").value(username))
        .andExpect(jsonPath("$.fullName").value("John Doe"))
        .andExpect(jsonPath("$.role").value("LIBRARIAN"));
  }

  @Test
  void createReader_withoutRole_shouldDefaultMember() throws Exception {
    String username = uniqueUsername();

    mvc.perform(
            post("/api/readers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "username": "%s",
                                  "fullName": "Default Member"
                                }
                                """
                        .formatted(username)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.username").value(username))
        .andExpect(jsonPath("$.role").value("MEMBER"));
  }

  @Test
  void createReader_invalid_shouldReturn400() throws Exception {
    mvc.perform(
            post("/api/readers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "username": "",
                                  "fullName": "",
                                  "role": "OWNER"
                                }
                                """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Validation failed"))
        .andExpect(jsonPath("$.errors").exists());
  }

  @Test
  void getReader_notFound_shouldReturn404() throws Exception {
    mvc.perform(get("/api/readers/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void listReaders_shouldReturnArray() throws Exception {
    createReaderAndReturnId("Member One", "MEMBER");
    createReaderAndReturnId("Member Two", "LIBRARIAN");

    mvc.perform(get("/api/readers").param("page", "0").param("size", "20"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray());
  }

  @Test
  void updateReader_shouldReturnUpdatedReader() throws Exception {
    Long id = createReaderAndReturnId("Old Name", "MEMBER");

    mvc.perform(
            put("/api/readers/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "username": "%s",
                                  "fullName": "New Name",
                                  "role": "ADMIN"
                                }
                                """
                        .formatted(uniqueUsername())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.fullName").value("New Name"))
        .andExpect(jsonPath("$.role").value("ADMIN"));
  }

  @Test
  void updateReader_notFound_shouldReturn404() throws Exception {
    mvc.perform(
            put("/api/readers/888888")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "username": "%s",
                                  "fullName": "Ghost",
                                  "role": "MEMBER"
                                }
                                """
                        .formatted(uniqueUsername())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void deleteReader_shouldReturn204AndThen404OnGet() throws Exception {
    Long id = createReaderAndReturnId("Delete Reader", "MEMBER");

    mvc.perform(delete("/api/readers/{id}", id)).andExpect(status().isNoContent());

    mvc.perform(get("/api/readers/{id}", id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  @Test
  void deleteReader_notFound_shouldReturn404() throws Exception {
    mvc.perform(delete("/api/readers/777777"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").exists());
  }

  private Long createReaderAndReturnId(String fullName, String role) throws Exception {
    MvcResult result =
        mvc.perform(
                post("/api/readers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                                {
                                  "username": "%s",
                                  "fullName": "%s",
                                  "role": "%s"
                                }
                                """
                            .formatted(uniqueUsername(), fullName, role)))
            .andExpect(status().isCreated())
            .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    return body.get("id").asLong();
  }

  private String uniqueUsername() {
    return "user_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
  }
}
