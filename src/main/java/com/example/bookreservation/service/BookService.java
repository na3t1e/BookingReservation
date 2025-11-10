package com.example.bookreservation.service;

import com.example.bookreservation.dto.BookDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

public interface BookService {
    BookDto create(BookDto dto);
    BookDto getById(Long id);
    Page<BookDto> findAll(String title, int page, int size);
    void delete(Long id);
    Slice<BookDto> findSlice(String title, Pageable pageable);
    BookDto update(Long id, BookDto dto);
}
