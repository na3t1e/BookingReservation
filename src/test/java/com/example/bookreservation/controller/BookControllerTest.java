/*
package com.example.bookreservation.controller;

import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean BookService bookService;
    @Autowired ObjectMapper mapper;

    @Test
    void createBook() throws Exception {
        BookDto inputDto = new BookDto(null, "Test", null, null, 1);
        BookDto responseDto = new BookDto(1L, "Test", null, null, 1);
        when(bookService.create(any())).thenReturn(responseDto);
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(inputDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test"))
                .andExpect(jsonPath("$.availableCopies").value(1));
    }

    @Test
    void getBookNotFound() throws Exception {
        when(bookService.getById(99L)).thenThrow(new NotFoundException("Book not found"));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Book not found"));
    }

    @Test
    void scrollReturnsSlice() throws Exception {
        Slice<BookDto> slice = new SliceImpl<>(List.of(
                BookDto.builder().id(1L).title("Clean Code").build()
        ), PageRequest.of(0, 20), true);

        when(bookService.findSlice(any(), any())).thenReturn(slice);

        mockMvc.perform(get("/api/books/scroll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.numberOfElements").value(1))
                .andExpect(jsonPath("$.totalElements").doesNotExist()); // Нет total!
    }

    @Test
    void pagedWithHeader() throws Exception {
        Page<BookDto> page = new PageImpl<>(List.of(
                BookDto.builder().id(1L).title("Clean Code").build()
        ), PageRequest.of(0, 20), 100);

        when(bookService.findAll(any(), anyInt(), anyInt())).thenReturn(page);

        mockMvc.perform(get("/api/books/paged"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Total-Count", "100"))
                .andExpect(jsonPath("$.totalElements").value(100));
    }
}*/
