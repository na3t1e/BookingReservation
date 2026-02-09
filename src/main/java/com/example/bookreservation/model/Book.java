package com.example.bookreservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Entity
@Data
public class Book {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Size(max = 255)
  @Column(nullable = false)
  private String title;

  @NotBlank
  @Size(max = 255)
  private String author;

  @NotBlank
  @Pattern(regexp = "^(\\d{10}|\\d{13})$")
  private String isbn;

  @NotNull
  @PositiveOrZero
  @Column(name = "available_copies", nullable = false)
  private Integer availableCopies = 0;

  @OneToMany(mappedBy = "book")
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private List<Reservation> reservations = new ArrayList<>();

  @ManyToMany(mappedBy = "favoriteBooks")
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Set<Reader> favoritedByReaders = new HashSet<>();

  @Version private Long version;
}
