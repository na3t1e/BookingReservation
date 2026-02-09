package com.example.bookreservation.catalogservice.dto;

public record BookDto(Long id, String title, String author, String isbn, Integer availableCopies) {}

