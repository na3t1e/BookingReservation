package com.example.bookreservation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.bookreservation.dto.ReaderCreateUpdateDto;
import com.example.bookreservation.dto.ReaderDto;
import com.example.bookreservation.model.Reader;
import com.example.bookreservation.model.Role;
import com.example.bookreservation.repository.ReaderRepository;
import com.example.bookreservation.service.impl.ReaderServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class ReaderServiceTest {

  private ReaderRepository readerRepository;
  private ReaderServiceImpl readerService;

  @BeforeEach
  void setUp() {
    readerRepository = Mockito.mock(ReaderRepository.class);
    readerService = new ReaderServiceImpl(readerRepository);
  }

  @Test
  void createReader_success() {
    ReaderCreateUpdateDto dto = new ReaderCreateUpdateDto("john_doe", "John Doe", "MEMBER");

    Reader savedReader = new Reader();
    savedReader.setId(1L);
    savedReader.setUsername(dto.username());
    savedReader.setFullName(dto.fullName());
    savedReader.setRole(Role.MEMBER);
    savedReader.setPassword("plain-text-password");

    when(readerRepository.save(any(Reader.class))).thenReturn(savedReader);

    ReaderDto result = readerService.create(dto);

    assertNotNull(result.id());
    assertEquals("john_doe", result.username());
    assertEquals("John Doe", result.fullName());
    assertEquals("MEMBER", result.role());
    verify(readerRepository, times(1)).save(any(Reader.class));
  }

  @Test
  void getById_success() {
    Reader reader = new Reader();
    reader.setId(1L);
    reader.setUsername("john_doe");
    reader.setFullName("John Doe");
    reader.setRole(Role.MEMBER);
    reader.setPassword("hashed");

    when(readerRepository.findById(1L)).thenReturn(Optional.of(reader));

    ReaderDto result = readerService.getById(1L);

    assertEquals(1L, result.id());
    assertEquals("john_doe", result.username());
    assertEquals("John Doe", result.fullName());
    assertEquals("MEMBER", result.role());
  }
}
