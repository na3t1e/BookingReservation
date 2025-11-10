package com.example.bookreservation.model;

import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@EqualsAndHashCode
public class BookAuthorId implements Serializable {
    private Long book;
    private Long author;
}