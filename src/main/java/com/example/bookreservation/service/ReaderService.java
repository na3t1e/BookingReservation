package com.example.bookreservation.service;

import com.example.bookreservation.dto.ReaderCreateUpdateDto;
import com.example.bookreservation.dto.ReaderDto;
import com.example.bookreservation.model.Reader;
import java.util.List;

public interface ReaderService {
  ReaderDto create(ReaderCreateUpdateDto dto);

  ReaderDto getById(Long id);

  Reader getByIdEntity(Long id);

  List<ReaderDto> findAll(int page, int size);

  ReaderDto update(Long id, ReaderCreateUpdateDto dto);

  void delete(Long id);

  boolean isAdmin(Long readerId);
}
