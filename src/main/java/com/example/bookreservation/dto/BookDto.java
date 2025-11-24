package com.example.bookreservation.dto;

import lombok.Builder;

@Builder(toBuilder = true)
public record BookDto(
        Long id,
        String title,
        String author,
        String isbn,
        Integer availableCopies
) {}