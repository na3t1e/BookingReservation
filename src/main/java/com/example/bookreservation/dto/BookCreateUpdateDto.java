package com.example.bookreservation.dto;

public record BookCreateUpdateDto(
        String title,
        String author,
        String isbn,
        Integer availableCopies
) {}