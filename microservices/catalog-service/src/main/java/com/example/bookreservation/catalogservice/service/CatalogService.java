package com.example.bookreservation.catalogservice.service;

import com.example.bookreservation.catalogservice.dto.BookAvailabilityDto;
import com.example.bookreservation.catalogservice.dto.BookCreateRequest;
import com.example.bookreservation.catalogservice.dto.BookDto;
import com.example.bookreservation.catalogservice.dto.PagedBooksResponse;
import com.example.bookreservation.catalogservice.dto.ScrollBooksResponse;
import com.example.bookreservation.catalogservice.exception.ConflictException;
import com.example.bookreservation.catalogservice.exception.NotFoundException;
import com.example.bookreservation.catalogservice.model.BookEntity;
import com.example.bookreservation.catalogservice.repository.BookRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CatalogService {

  private final BookRepository bookRepository;
  private final DatabaseClient databaseClient;
  private final Validator validator;

  public CatalogService(
      BookRepository bookRepository, DatabaseClient databaseClient, Validator validator) {
    this.bookRepository = bookRepository;
    this.databaseClient = databaseClient;
    this.validator = validator;
  }

  public Mono<BookDto> create(BookCreateRequest request) {
    BookEntity entity = new BookEntity();
    entity.setTitle(request.title());
    entity.setAuthor(request.author());
    entity.setIsbn(request.isbn());
    entity.setAvailableCopies(request.availableCopies());
    validateEntity(entity);

    return bookRepository.save(entity).map(this::toDto);
  }

  public Mono<BookDto> getById(Long id) {
    return findEntity(id).map(this::toDto);
  }

  public Mono<PagedBooksResponse> findAll(String title, int page, int size) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), 50);
    long offset = (long) safePage * safeSize;
    String titleFilter = normalizeFilter(title);

    Mono<Long> totalMono = countBooks(titleFilter);
    Mono<List<BookDto>> booksMono = fetchBooks(titleFilter, safeSize, offset);

    return Mono.zip(booksMono, totalMono).map(tuple -> new PagedBooksResponse(tuple.getT1(), tuple.getT2()));
  }

  public Mono<ScrollBooksResponse> scroll(String title, int page, int size) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), 50);
    long offset = (long) safePage * safeSize;
    String titleFilter = normalizeFilter(title);

    return fetchBooks(titleFilter, safeSize + 1, offset)
        .map(
            books -> {
              boolean hasNext = books.size() > safeSize;
              List<BookDto> visible = hasNext ? books.subList(0, safeSize) : books;
              return new ScrollBooksResponse(visible, hasNext);
            });
  }

  public Mono<BookDto> update(Long id, BookCreateRequest request) {
    return findEntity(id)
        .flatMap(
            entity -> {
              entity.setTitle(request.title());
              entity.setAuthor(request.author());
              entity.setIsbn(request.isbn());
              entity.setAvailableCopies(request.availableCopies());
              validateEntity(entity);
              return bookRepository.save(entity);
            })
        .map(this::toDto);
  }

  public Mono<Void> delete(Long id) {
    return bookRepository
        .existsById(id)
        .flatMap(
            exists -> {
              if (!exists) {
                return Mono.error(new NotFoundException("Book not found: " + id));
              }
              return bookRepository.deleteById(id);
            });
  }

  public Mono<BookAvailabilityDto> getAvailability(Long id) {
    return findEntity(id).map(book -> new BookAvailabilityDto(book.getId(), book.getAvailableCopies()));
  }

  public Mono<Void> reserveCopy(Long id) {
    return databaseClient
        .sql(
            """
            update book
               set available_copies = available_copies - 1
             where id = :id
               and available_copies > 0
            """)
        .bind("id", id)
        .fetch()
        .rowsUpdated()
        .flatMap(
            updated -> {
              if (updated > 0) {
                return Mono.empty();
              }
              return bookRepository
                  .existsById(id)
                  .flatMap(
                      exists -> {
                        if (!exists) {
                          return Mono.error(new NotFoundException("Book not found: " + id));
                        }
                        return Mono.error(new ConflictException("No available copies for book: " + id));
                      });
            });
  }

  public Mono<Void> releaseCopy(Long id) {
    return databaseClient
        .sql(
            """
            update book
               set available_copies = available_copies + 1
             where id = :id
            """)
        .bind("id", id)
        .fetch()
        .rowsUpdated()
        .flatMap(
            updated -> {
              if (updated == 0) {
                return Mono.error(new NotFoundException("Book not found: " + id));
              }
              return Mono.empty();
            });
  }

  private Mono<BookEntity> findEntity(Long id) {
    return bookRepository
        .findById(id)
        .switchIfEmpty(Mono.error(new NotFoundException("Book not found: " + id)));
  }

  private Mono<Long> countBooks(String titleFilter) {
    if (titleFilter == null) {
      return databaseClient
          .sql("select count(*) as total from book")
          .map((row, metadata) -> row.get("total", Long.class))
          .one();
    }

    return databaseClient
        .sql("select count(*) as total from book where lower(title) like lower(:title)")
        .bind("title", titleFilter)
        .map((row, metadata) -> row.get("total", Long.class))
        .one();
  }

  private Mono<List<BookDto>> fetchBooks(String titleFilter, int limit, long offset) {
    if (titleFilter == null) {
      return databaseClient
          .sql(
              """
              select id, title, author, isbn, available_copies
                from book
               order by id
               limit :limit offset :offset
              """)
          .bind("limit", limit)
          .bind("offset", offset)
          .map(
              (row, metadata) ->
                  new BookDto(
                      row.get("id", Long.class),
                      row.get("title", String.class),
                      row.get("author", String.class),
                      row.get("isbn", String.class),
                      row.get("available_copies", Integer.class)))
          .all()
          .collectList();
    }

    return databaseClient
        .sql(
            """
            select id, title, author, isbn, available_copies
              from book
             where lower(title) like lower(:title)
             order by id
             limit :limit offset :offset
            """)
        .bind("title", titleFilter)
        .bind("limit", limit)
        .bind("offset", offset)
        .map(
            (row, metadata) ->
                new BookDto(
                    row.get("id", Long.class),
                    row.get("title", String.class),
                    row.get("author", String.class),
                    row.get("isbn", String.class),
                    row.get("available_copies", Integer.class)))
        .all()
        .collectList();
  }

  private String normalizeFilter(String title) {
    if (title == null || title.isBlank()) {
      return null;
    }
    return "%" + title.trim() + "%";
  }

  private void validateEntity(BookEntity entity) {
    Set<ConstraintViolation<BookEntity>> violations = validator.validate(entity);
    if (!violations.isEmpty()) {
      String message = violations.stream().map(ConstraintViolation::getMessage).findFirst().orElse("Validation failed");
      throw new IllegalArgumentException(message);
    }
  }

  private BookDto toDto(BookEntity entity) {
    return new BookDto(
        entity.getId(),
        entity.getTitle(),
        entity.getAuthor(),
        entity.getIsbn(),
        entity.getAvailableCopies());
  }
}

