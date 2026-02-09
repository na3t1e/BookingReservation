package com.example.bookreservation.catalogservice.dto;

import java.util.List;

public record PagedBooksResponse(List<BookDto> books, long total) {}

