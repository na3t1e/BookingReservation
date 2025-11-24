package com.example.bookreservation.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@IdClass(BookAuthorId.class)
public class BookAuthor {
    @Id
    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;

    @Id
    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

    @Column(name = "contribution_role")
    private String contributionRole; // e.g. "Main Author", "Co-Author"
}