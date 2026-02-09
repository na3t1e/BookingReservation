package com.example.bookreservation.catalogservice.repository;

import com.example.bookreservation.catalogservice.model.BookEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface BookRepository extends ReactiveCrudRepository<BookEntity, Long> {}

