package com.example.bookreservation.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
public class Author {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;
}