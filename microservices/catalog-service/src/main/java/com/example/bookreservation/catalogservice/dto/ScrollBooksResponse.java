package com.example.bookreservation.catalogservice.dto;

import java.util.List;

public record ScrollBooksResponse(List<BookDto> books, boolean hasNext) {}

