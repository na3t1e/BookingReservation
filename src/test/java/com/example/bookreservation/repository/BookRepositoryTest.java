package com.example.bookreservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.bookreservation.model.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class BookRepositoryTest {

  @Autowired private BookRepository bookRepository;

  @Test
  void saveAndFindById_success() {
    Book book = new Book();
    book.setTitle("Clean Code");
    book.setAuthor("Robert Martin");
    book.setIsbn("9780132350884");
    book.setAvailableCopies(5);

    Book saved = bookRepository.save(book);
    assertThat(saved.getId()).isNotNull();

    Book found = bookRepository.findById(saved.getId()).orElseThrow();
    assertThat(found.getTitle()).isEqualTo("Clean Code");
    assertThat(found.getAuthor()).isEqualTo("Robert Martin");
  }

  @Test
  void findByTitleContainingIgnoreCase_success() {
    Book book = new Book();
    book.setTitle("Spring Boot in Action");
    book.setAuthor("Craig Walls");
    book.setIsbn("9781617292545");
    book.setAvailableCopies(1);

    bookRepository.save(book);

    var page =
        bookRepository.findByTitleContainingIgnoreCase(
            "spring", org.springframework.data.domain.PageRequest.of(0, 10));

    assertThat(page.getTotalElements()).isEqualTo(1);
    assertThat(page.getContent().get(0).getTitle()).containsIgnoringCase("Spring Boot in Action");
  }
}
