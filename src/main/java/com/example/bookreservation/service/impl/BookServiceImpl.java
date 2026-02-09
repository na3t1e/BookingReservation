package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.BookCreateUpdateDto;
import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.model.Book;
import com.example.bookreservation.repository.BookRepository;
import com.example.bookreservation.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

  private final BookRepository bookRepository;

  @Override
  @Transactional
  public BookDto create(BookCreateUpdateDto dto) {
    Book book = new Book();
    book.setTitle(dto.title());
    book.setAuthor(dto.author());
    book.setIsbn(dto.isbn());
    book.setAvailableCopies(dto.availableCopies() != null ? dto.availableCopies() : 0);

    return toDto(bookRepository.save(book));
  }

  @Override
  @Transactional(readOnly = true)
  public BookDto getById(Long id) {
    return bookRepository
        .findById(id)
        .map(this::toDto)
        .orElseThrow(() -> new NotFoundException("Book not found: " + id));
  }

  @Override
  @Transactional(readOnly = true)
  public Book getByIdEntity(Long id) {
    return bookRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Book not found: " + id));
  }

  @Override
  @Transactional(readOnly = true)
  public Page<BookDto> findAll(String title, int page, int size) {
    Pageable pageable = PageRequest.of(page, Math.min(size, 50));

    Page<Book> result =
        (title == null || title.isBlank())
            ? bookRepository.findAll(pageable)
            : bookRepository.findByTitleContainingIgnoreCase(title, pageable);

    return result.map(this::toDto);
  }

  @Override
  @Transactional(readOnly = true)
  public Slice<BookDto> findAllSlice(String title, int page, int size) {
    Pageable pageable = PageRequest.of(page, Math.min(size, 50));

    Slice<Book> result =
        (title == null || title.isBlank())
            ? bookRepository.findAllBy(pageable)
            : bookRepository.findSliceByTitleContainingIgnoreCase(title, pageable);

    return result.map(this::toDto);
  }

  @Override
  @Transactional
  public BookDto update(Long id, BookCreateUpdateDto dto) {
    Book book =
        bookRepository
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Book not found: " + id));

    book.setTitle(dto.title());
    book.setAuthor(dto.author());
    book.setIsbn(dto.isbn());

    if (dto.availableCopies() != null) {
      book.setAvailableCopies(dto.availableCopies());
    }

    return toDto(bookRepository.save(book));
  }

  @Override
  @Transactional
  public void delete(Long id) {
    if (!bookRepository.existsById(id)) {
      throw new NotFoundException("Book not found: " + id);
    }
    bookRepository.deleteById(id);
  }

  @Override
  @Transactional
  public void decrementAvailableCopies(Long bookId) {
    Book book = getByIdEntity(bookId);

    if (book.getAvailableCopies() <= 0) {
      throw new IllegalStateException("No copies available to reserve");
    }

    book.setAvailableCopies(book.getAvailableCopies() - 1);

    try {
      bookRepository.save(book);
    } catch (OptimisticLockingFailureException e) {
      throw new IllegalStateException("Concurrent modification of book copies");
    }
  }

  @Override
  @Transactional
  public void incrementAvailableCopies(Long bookId) {
    Book book = getByIdEntity(bookId);
    book.setAvailableCopies(book.getAvailableCopies() + 1);
    bookRepository.save(book);
  }

  private BookDto toDto(Book book) {
    return BookDto.builder()
        .id(book.getId())
        .title(book.getTitle())
        .author(book.getAuthor())
        .isbn(book.getIsbn())
        .availableCopies(book.getAvailableCopies())
        .build();
  }
}
