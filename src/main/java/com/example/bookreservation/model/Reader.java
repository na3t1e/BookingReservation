package com.example.bookreservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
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
public class Reader {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @NotBlank
  @Size(min = 3, max = 100)
  @Column(nullable = false, unique = true)
  private String username;

  @NotBlank
  @Column(nullable = false)
  private String password;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Role role;

  @NotBlank
  @Size(min = 2, max = 200)
  @Column(name = "full_name")
  private String fullName;

  @OneToMany(mappedBy = "reader")
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private List<Reservation> reservations = new ArrayList<>();

  @ManyToMany
  @JoinTable(
      name = "reader_favorite_book",
      joinColumns = @JoinColumn(name = "reader_id"),
      inverseJoinColumns = @JoinColumn(name = "book_id"))
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  private Set<Book> favoriteBooks = new HashSet<>();
}
