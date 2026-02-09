package com.example.bookreservation.controller;

import com.example.bookreservation.dto.ReaderCreateUpdateDto;
import com.example.bookreservation.dto.ReaderDto;
import com.example.bookreservation.service.ReaderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/readers")
@RequiredArgsConstructor
public class ReaderController {

  private final ReaderService readerService;

  @PostMapping
  public ResponseEntity<ReaderDto> create(@Valid @RequestBody ReaderCreateUpdateDto dto) {
    return ResponseEntity.status(201).body(readerService.create(dto));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ReaderDto> get(@PathVariable("id") Long id) {
    return ResponseEntity.ok(readerService.getById(id));
  }

  @GetMapping
  public ResponseEntity<List<ReaderDto>> list(
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return ResponseEntity.ok(readerService.findAll(page, size));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ReaderDto> update(
      @PathVariable("id") Long id, @Valid @RequestBody ReaderCreateUpdateDto dto) {
    return ResponseEntity.ok(readerService.update(id, dto));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
    readerService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
