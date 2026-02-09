package com.example.bookreservation.repository;

import com.example.bookreservation.model.Reader;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReaderRepository extends JpaRepository<Reader, Long> {}
