package com.example.bookreservation.service;

import com.example.bookreservation.dto.ReservationDto;

import java.util.List;

public interface ReservationService {
    ReservationDto create(ReservationDto dto);
    ReservationDto getById(Long id);
    List<ReservationDto> findByUser(Long userId);
    void cancel(Long id);
}
