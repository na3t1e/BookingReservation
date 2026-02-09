package com.example.bookreservation.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.*;

@Embeddable
@EqualsAndHashCode
public class BookAuthorId implements Serializable {
  private Long book;
  private Long author;
}
