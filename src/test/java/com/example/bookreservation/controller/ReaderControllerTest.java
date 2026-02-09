package com.example.bookreservation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bookreservation.service.ReaderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReaderController.class)
class ReaderControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ReaderService readerService;

  @Test
  void createReader_invalid_shouldReturn400() throws Exception {
    mockMvc
        .perform(
            post("/api/readers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                                {
                                  "username": "",
                                  "fullName": "",
                                  "role": "UNKNOWN"
                                }
                                """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Validation failed"))
        .andExpect(jsonPath("$.errors").exists());
  }
}
