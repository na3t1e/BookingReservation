package com.example.bookreservation.service;

import com.example.bookreservation.dto.ReservationCreateDto;
import com.example.bookreservation.dto.ReservationDto;

import java.util.List;

public interface ReservationService {
    ReservationDto create(ReservationCreateDto createDto);
    ReservationDto getById(Long id);
    List<ReservationDto> findByUser(Long userId);
    void cancel(Long reservationId, Long performedByUserId);
}