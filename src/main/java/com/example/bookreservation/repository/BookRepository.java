package com.example.bookreservation.repository;

import com.example.bookreservation.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
  Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

  Slice<Book> findAllBy(Pageable pageable);

  Slice<Book> findSliceByTitleContainingIgnoreCase(String title, Pageable pageable);
}
