package com.example.bookreservation.catalogservice.controller;

import com.example.bookreservation.catalogservice.dto.BookCreateRequest;
import com.example.bookreservation.catalogservice.dto.BookDto;
import com.example.bookreservation.catalogservice.service.CatalogService;
import jakarta.validation.Valid;
import java.util.List;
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
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/books")
public class BookController {

  private final CatalogService catalogService;

  public BookController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @PostMapping
  public Mono<ResponseEntity<BookDto>> create(@Valid @RequestBody BookCreateRequest request) {
    return catalogService.create(request).map(created -> ResponseEntity.status(201).body(created));
  }

  @GetMapping("/{id}")
  public Mono<BookDto> getById(@PathVariable Long id) {
    return catalogService.getById(id);
  }

  @GetMapping
  public Mono<ResponseEntity<List<BookDto>>> list(
      @RequestParam(required = false) String title,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return catalogService
        .findAll(title, page, size)
        .map(
            response ->
                ResponseEntity.ok()
                    .header("X-Total-Count", String.valueOf(response.total()))
                    .body(response.books()));
  }

  @GetMapping("/scroll")
  public Mono<ResponseEntity<List<BookDto>>> scroll(
      @RequestParam(required = false) String title,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return catalogService
        .scroll(title, page, size)
        .map(
            response ->
                ResponseEntity.ok()
                    .header("X-Has-Next", String.valueOf(response.hasNext()))
                    .body(response.books()));
  }

  @PutMapping("/{id}")
  public Mono<BookDto> update(@PathVariable Long id, @Valid @RequestBody BookCreateRequest request) {
    return catalogService.update(id, request);
  }

  @DeleteMapping("/{id}")
  public Mono<ResponseEntity<Void>> delete(@PathVariable Long id) {
    return catalogService.delete(id).thenReturn(ResponseEntity.noContent().build());
  }
}

