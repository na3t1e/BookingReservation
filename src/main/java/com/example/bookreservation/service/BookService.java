package com.example.bookreservation.service;

import com.example.bookreservation.dto.BookCreateUpdateDto;
import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;

public interface BookService {
  BookDto create(BookCreateUpdateDto dto);

  BookDto getById(Long id);

  Book getByIdEntity(Long id);

  Page<BookDto> findAll(String title, int page, int size);

  Slice<BookDto> findAllSlice(String title, int page, int size);

  BookDto update(Long id, BookCreateUpdateDto dto);

  void delete(Long id);

  void decrementAvailableCopies(Long bookId);

  void incrementAvailableCopies(Long bookId);
}
