package com.example.bookreservation.reservationservice.controller;

import com.example.bookreservation.reservationservice.dto.ReservationCreateRequest;
import com.example.bookreservation.reservationservice.dto.ReservationDto;
import com.example.bookreservation.reservationservice.service.ReservationService;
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

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

  private final ReservationService reservationService;

  public ReservationController(ReservationService reservationService) {
    this.reservationService = reservationService;
  }

  @PostMapping
  public ResponseEntity<ReservationDto> create(@Valid @RequestBody ReservationCreateRequest request) {
    return ResponseEntity.status(201).body(reservationService.create(request));
  }

  @GetMapping("/{id}")
  public ReservationDto getById(@PathVariable Long id) {
    return reservationService.getById(id);
  }

  @GetMapping("/by-reader/{readerId}")
  public ResponseEntity<List<ReservationDto>> findByReader(
      @PathVariable Long readerId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    var result = reservationService.findByReader(readerId, page, size);
    return ResponseEntity.ok()
        .header("X-Total-Count", String.valueOf(result.getTotalElements()))
        .body(result.getContent());
  }

  @PutMapping("/{id}")
  public ReservationDto update(
      @PathVariable Long id, @Valid @RequestBody ReservationCreateRequest request) {
    return reservationService.update(id, request);
  }

  @PostMapping("/{id}/cancel")
  public ResponseEntity<Void> cancel(
      @PathVariable Long id, @RequestParam("readerId") Long performedByReaderId) {
    reservationService.cancel(id, performedByReaderId);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @PathVariable Long id, @RequestParam("readerId") Long performedByReaderId) {
    reservationService.delete(id, performedByReaderId);
    return ResponseEntity.noContent().build();
  }
}

