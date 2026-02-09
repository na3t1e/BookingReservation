package com.example.bookreservation.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.bookreservation.dto.BookCreateUpdateDto;
import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.repository.BookRepository;
import com.example.bookreservation.service.impl.BookServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class BookServiceTest {

  private BookRepository bookRepository;
  private BookServiceImpl bookService;

  @BeforeEach
  void setUp() {
    bookRepository = Mockito.mock(BookRepository.class);
    bookService = new BookServiceImpl(bookRepository); // Только репозиторий
  }

  @Test
  void createBook_success() {
    BookCreateUpdateDto dto =
        new BookCreateUpdateDto("Clean Code", "Robert Martin", "9780132350884", 5);

    Book savedBook = new Book();
    savedBook.setId(1L);
    savedBook.setTitle(dto.title());
    savedBook.setAuthor(dto.author());
    savedBook.setIsbn(dto.isbn());
    savedBook.setAvailableCopies(dto.availableCopies());

    when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

    BookDto res = bookService.create(dto);

    assertNotNull(res.id());
    assertEquals("Clean Code", res.title());
    verify(bookRepository, times(1)).save(any(Book.class));
  }

  @Test
  void getById_success() {
    Book book = new Book();
    book.setId(1L);
    book.setTitle("Clean Code");
    book.setAuthor("Robert Martin");

    when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

    BookDto res = bookService.getById(1L);

    assertEquals(1L, res.id());
    assertEquals("Clean Code", res.title());
  }
}
