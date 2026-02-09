package com.example.bookreservation.readerservice.controller;

import com.example.bookreservation.readerservice.dto.ReaderCreateRequest;
import com.example.bookreservation.readerservice.dto.ReaderDto;
import com.example.bookreservation.readerservice.service.ReaderAppService;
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
@RequestMapping("/api/readers")
public class ReaderController {

  private final ReaderAppService readerAppService;

  public ReaderController(ReaderAppService readerAppService) {
    this.readerAppService = readerAppService;
  }

  @PostMapping
  public Mono<ResponseEntity<ReaderDto>> create(@Valid @RequestBody ReaderCreateRequest request) {
    return readerAppService
        .create(request)
        .map(readerDto -> ResponseEntity.status(201).body(readerDto));
  }

  @GetMapping("/{id}")
  public Mono<ReaderDto> get(@PathVariable Long id) {
    return readerAppService.getById(id);
  }

  @GetMapping
  public Mono<ResponseEntity<List<ReaderDto>>> list(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    return readerAppService
        .findAll(page, size)
        .map(
            result ->
                ResponseEntity.ok()
                    .header("X-Total-Count", String.valueOf(result.getTotalElements()))
                    .body(result.getContent()));
  }

  @PutMapping("/{id}")
  public Mono<ReaderDto> update(
      @PathVariable Long id, @Valid @RequestBody ReaderCreateRequest request) {
    return readerAppService.update(id, request);
  }

  @DeleteMapping("/{id}")
  public Mono<ResponseEntity<Void>> delete(@PathVariable Long id) {
    return readerAppService.delete(id).thenReturn(ResponseEntity.noContent().build());
  }
}

