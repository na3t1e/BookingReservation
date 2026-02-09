package com.example.bookreservation.catalogservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("book")
public class BookEntity {

  @Id private Long id;

  @NotBlank
  @Size(max = 255)
  private String title;

  @NotBlank
  @Size(max = 255)
  private String author;

  @NotBlank
  @Pattern(regexp = "^(\\d{10}|\\d{13})$")
  private String isbn;

  @NotNull
  @PositiveOrZero
  @Column("available_copies")
  private Integer availableCopies;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getIsbn() {
    return isbn;
  }

  public void setIsbn(String isbn) {
    this.isbn = isbn;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public Integer getAvailableCopies() {
    return availableCopies;
  }

  public void setAvailableCopies(Integer availableCopies) {
    this.availableCopies = availableCopies;
  }
}

