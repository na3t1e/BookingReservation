package com.example.bookreservation.catalogservice.controller;

import com.example.bookreservation.catalogservice.dto.BookAvailabilityDto;
import com.example.bookreservation.catalogservice.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/internal/books")
public class InternalBookController {

  private final CatalogService catalogService;

  public InternalBookController(CatalogService catalogService) {
    this.catalogService = catalogService;
  }

  @GetMapping("/{id}")
  public Mono<BookAvailabilityDto> getAvailability(@PathVariable Long id) {
    return catalogService.getAvailability(id);
  }

  @PostMapping("/{id}/reserve-copy")
  public Mono<ResponseEntity<Void>> reserveCopy(@PathVariable Long id) {
    return catalogService.reserveCopy(id).thenReturn(ResponseEntity.noContent().build());
  }

  @PostMapping("/{id}/release-copy")
  public Mono<ResponseEntity<Void>> releaseCopy(@PathVariable Long id) {
    return catalogService.releaseCopy(id).thenReturn(ResponseEntity.noContent().build());
  }
}

