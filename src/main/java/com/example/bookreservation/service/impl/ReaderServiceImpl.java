package com.example.bookreservation.service.impl;

import com.example.bookreservation.dto.ReaderCreateUpdateDto;
import com.example.bookreservation.dto.ReaderDto;
import com.example.bookreservation.exception.NotFoundException;
import com.example.bookreservation.model.Reader;
import com.example.bookreservation.model.Role;
import com.example.bookreservation.repository.ReaderRepository;
import com.example.bookreservation.service.ReaderService;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReaderServiceImpl implements ReaderService {

  private final ReaderRepository readerRepository;

  @Override
  @Transactional
  public ReaderDto create(ReaderCreateUpdateDto dto) {
    Reader reader = new Reader();
    reader.setUsername(dto.username());
    reader.setPassword("plain-text-password");
    reader.setFullName(dto.fullName());
    reader.setRole(resolveRole(dto.role()));
    return toDto(readerRepository.save(reader));
  }

  @Override
  @Transactional(readOnly = true)
  public ReaderDto getById(Long id) {
    return readerRepository
        .findById(id)
        .map(this::toDto)
        .orElseThrow(() -> new NotFoundException("User not found: " + id));
  }

  @Override
  @Transactional(readOnly = true)
  public Reader getByIdEntity(Long id) {
    return readerRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("User not found: " + id));
  }

  @Override
  @Transactional(readOnly = true)
  public List<ReaderDto> findAll(int page, int size) {
    return readerRepository.findAll(PageRequest.of(page, Math.min(size, 50))).stream()
        .map(this::toDto)
        .toList();
  }

  @Override
  @Transactional
  public ReaderDto update(Long id, ReaderCreateUpdateDto dto) {
    Reader reader =
        readerRepository
            .findById(id)
            .orElseThrow(() -> new NotFoundException("Reader not found: " + id));

    reader.setUsername(dto.username());
    reader.setFullName(dto.fullName());
    reader.setRole(resolveRole(dto.role()));
    return toDto(readerRepository.save(reader));
  }

  @Override
  @Transactional
  public void delete(Long id) {
    if (!readerRepository.existsById(id)) {
      throw new NotFoundException("User not found: " + id);
    }
    readerRepository.deleteById(id);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean isAdmin(Long readerId) {
    return readerRepository
        .findById(readerId)
        .map(reader -> reader.getRole() == Role.ADMIN)
        .orElse(false);
  }

  private Role resolveRole(String roleValue) {
    if (roleValue == null || roleValue.isBlank()) {
      return Role.MEMBER;
    }
    return Role.valueOf(roleValue.toUpperCase(Locale.ROOT));
  }

  private ReaderDto toDto(Reader reader) {
    return ReaderDto.builder()
        .id(reader.getId())
        .username(reader.getUsername())
        .fullName(reader.getFullName())
        .role(reader.getRole().name())
        .build();
  }
}
