package com.example.bookreservation.model;

import jakarta.persistence.*;
import lombok.Data;
@Entity
@Data
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String author;

    private String isbn;

    @Column(name = "available_copies", nullable = false)
    private Integer availableCopies = 0;

    @Version
    private Long version;
}