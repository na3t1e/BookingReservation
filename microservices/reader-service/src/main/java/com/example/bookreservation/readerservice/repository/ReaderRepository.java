package com.example.bookreservation.readerservice.repository;

import com.example.bookreservation.readerservice.model.ReaderEntity;
import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface ReaderRepository
    extends CrudRepository<ReaderEntity, Long>, PagingAndSortingRepository<ReaderEntity, Long> {

  Optional<ReaderEntity> findByUsername(String username);

  boolean existsByUsername(String username);
}

