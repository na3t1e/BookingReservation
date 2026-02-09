package com.example.bookreservation.controller;

import com.example.bookreservation.dto.ReservationCreateDto;
import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.service.ReservationService;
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
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

  private final ReservationService reservationService;

  @PostMapping
  public ResponseEntity<ReservationDto> create(@Valid @RequestBody ReservationCreateDto dto) {
    return ResponseEntity.status(201).body(reservationService.create(dto));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ReservationDto> get(@PathVariable("id") Long id) {
    return ResponseEntity.ok(reservationService.getById(id));
  }

  @GetMapping("/by-reader/{readerId}")
  public ResponseEntity<List<ReservationDto>> byReader(
      @PathVariable("readerId") Long readerId,
      @RequestParam(value = "page", defaultValue = "0") int page,
      @RequestParam(value = "size", defaultValue = "20") int size) {
    return ResponseEntity.ok(reservationService.findByReader(readerId, page, size));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ReservationDto> update(
      @PathVariable("id") Long id, @Valid @RequestBody ReservationCreateDto dto) {
    return ResponseEntity.ok(reservationService.update(id, dto));
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<Void> cancel(
      @PathVariable("id") Long id, @RequestParam("readerId") Long readerId) {
    reservationService.cancel(id, readerId);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @PathVariable("id") Long id, @RequestParam("readerId") Long readerId) {
    reservationService.delete(id, readerId);
    return ResponseEntity.noContent().build();
  }
}
