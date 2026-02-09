package com.example.bookreservation.controller;

import com.example.bookreservation.dto.BookCreateUpdateDto;
import com.example.bookreservation.dto.BookDto;
import com.example.bookreservation.service.BookService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Slice;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

  private final BookService bookService;

  @PostMapping
  public ResponseEntity<BookDto> create(@Valid @RequestBody BookCreateUpdateDto dto) {
    return ResponseEntity.status(201).body(bookService.create(dto));
  }

  @GetMapping("/{id}")
  public ResponseEntity<BookDto> getById(@PathVariable("id") Long id) {
    return ResponseEntity.ok(bookService.getById(id));
  }

  @GetMapping
  public ResponseEntity<List<BookDto>> findAll(
      @RequestParam(value = "title", required = false) String title,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    Page<BookDto> books = bookService.findAll(title, page, size);
    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(books.getTotalElements()))
        .body(books.getContent());
  }

  @GetMapping("/scroll")
  public ResponseEntity<List<BookDto>> findAllScroll(
      @RequestParam(value = "title", required = false) String title,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    Slice<BookDto> books = bookService.findAllSlice(title, page, size);
    return ResponseEntity.ok()
        .header("X-Has-Next", String.valueOf(books.hasNext()))
        .body(books.getContent());
  }

  @PutMapping("/{id}")
  public ResponseEntity<BookDto> update(
      @PathVariable("id") Long id, @Valid @RequestBody BookCreateUpdateDto dto) {
    return ResponseEntity.ok(bookService.update(id, dto));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
    bookService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
