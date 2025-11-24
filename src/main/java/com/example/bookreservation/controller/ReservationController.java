package com.example.bookreservation.controller;

import com.example.bookreservation.dto.ReservationCreateDto;
import com.example.bookreservation.dto.ReservationDto;
import com.example.bookreservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    // Создание — используем DTO без id и статуса
    @PostMapping
    public ResponseEntity<ReservationDto> create(@Valid @RequestBody ReservationCreateDto dto) {
        return ResponseEntity.status(201).body(reservationService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationDto> get(@PathVariable("id") Long id) {
        return ResponseEntity.ok(reservationService.getById(id));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<List<ReservationDto>> byUser(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(reservationService.findByUser(userId));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(
            @PathVariable("id") Long id,
            @RequestParam("userId") Long userId) {
        reservationService.cancel(id, userId);
        return ResponseEntity.noContent().build();
    }
}