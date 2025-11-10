package com.example.bookreservation.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class BookDto {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Integer availableCopies;
}
