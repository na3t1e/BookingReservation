package com.example.bookreservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bookreservation.BookReservationApplication;
import com.example.bookreservation.model.Reader;
import com.example.bookreservation.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = BookReservationApplication.class)
class ReaderRepositoryTest {

  @Autowired private ReaderRepository readerRepository;

  @Test
  void saveAndFind_success() {
    Reader reader = new Reader();
    reader.setUsername("user1");
    reader.setPassword("hashed-password");
    reader.setRole(Role.MEMBER);
    reader.setFullName("Ivan Ivanov");

    Reader saved = readerRepository.save(reader);

    assertThat(saved.getId()).isNotNull();

    Reader found = readerRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getUsername()).isEqualTo("user1");
    assertThat(found.getFullName()).isEqualTo("Ivan Ivanov");
  }
}
