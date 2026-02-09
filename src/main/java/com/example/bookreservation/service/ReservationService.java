package com.example.bookreservation.service;

import com.example.bookreservation.dto.ReservationCreateDto;
import com.example.bookreservation.dto.ReservationDto;
import java.util.List;

public interface ReservationService {
  ReservationDto create(ReservationCreateDto createDto);

  ReservationDto getById(Long id);

  List<ReservationDto> findByReader(Long readerId, int page, int size);

  ReservationDto update(Long id, ReservationCreateDto updateDto);

  void delete(Long reservationId, Long performedByReaderId);

  void cancel(Long reservationId, Long performedByReaderId);
}
