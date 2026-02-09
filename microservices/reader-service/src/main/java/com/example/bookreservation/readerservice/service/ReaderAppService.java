package com.example.bookreservation.readerservice.service;

import com.example.bookreservation.readerservice.dto.ReaderCreateRequest;
import com.example.bookreservation.readerservice.dto.ReaderDto;
import com.example.bookreservation.readerservice.dto.ReaderSummaryDto;
import com.example.bookreservation.readerservice.exception.ConflictException;
import com.example.bookreservation.readerservice.exception.NotFoundException;
import com.example.bookreservation.readerservice.model.ReaderEntity;
import com.example.bookreservation.readerservice.model.Role;
import com.example.bookreservation.readerservice.repository.ReaderRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Scheduler;
import reactor.core.scheduler.Schedulers;

@Service
public class ReaderAppService {

  private static final String DEFAULT_PASSWORD = "plain-text-password";

  private final ReaderRepository readerRepository;
  private final Validator validator;
  private final Scheduler jdbcScheduler = Schedulers.boundedElastic();

  public ReaderAppService(ReaderRepository readerRepository, Validator validator) {
    this.readerRepository = readerRepository;
    this.validator = validator;
  }

  public Mono<ReaderDto> create(ReaderCreateRequest request) {
    return Mono.fromCallable(
            () -> {
              if (readerRepository.existsByUsername(request.username())) {
                throw new ConflictException("Reader with username already exists: " + request.username());
              }
              ReaderEntity entity = new ReaderEntity();
              entity.setUsername(request.username());
              entity.setPassword(resolvePasswordForCreate(request.password()));
              entity.setFullName(request.fullName());
              entity.setRole(parseRole(request.role()));
              validateEntity(entity);
              return toDto(readerRepository.save(entity));
            })
        .subscribeOn(jdbcScheduler);
  }

  public Mono<ReaderDto> getById(Long id) {
    return getEntity(id).map(this::toDto);
  }

  public Mono<ReaderSummaryDto> getSummary(Long id) {
    return getEntity(id).map(entity -> new ReaderSummaryDto(entity.getId(), entity.getRole().name()));
  }

  public Mono<Boolean> exists(Long id) {
    return Mono.fromCallable(() -> readerRepository.existsById(id)).subscribeOn(jdbcScheduler);
  }

  public Mono<Boolean> isAdmin(Long id) {
    return getEntity(id).map(entity -> entity.getRole() == Role.ADMIN);
  }

  public Mono<Page<ReaderDto>> findAll(int page, int size) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), 50);

    return Mono.fromCallable(() -> readerRepository.findAll(PageRequest.of(safePage, safeSize)))
        .subscribeOn(jdbcScheduler)
        .map(result -> result.map(this::toDto));
  }

  public Mono<ReaderDto> update(Long id, ReaderCreateRequest request) {
    return Mono.fromCallable(
            () -> {
              ReaderEntity entity =
                  readerRepository
                      .findById(id)
                      .orElseThrow(() -> new NotFoundException("Reader not found: " + id));

              if (!entity.getUsername().equals(request.username())
                  && readerRepository.existsByUsername(request.username())) {
                throw new ConflictException(
                    "Reader with username already exists: " + request.username());
              }

              entity.setUsername(request.username());
              entity.setPassword(resolvePasswordForUpdate(entity.getPassword(), request.password()));
              entity.setFullName(request.fullName());
              entity.setRole(parseRole(request.role()));
              validateEntity(entity);

              return toDto(readerRepository.save(entity));
            })
        .subscribeOn(jdbcScheduler);
  }

  public Mono<Void> delete(Long id) {
    return Mono.fromRunnable(
            () -> {
              if (!readerRepository.existsById(id)) {
                throw new NotFoundException("Reader not found: " + id);
              }
              readerRepository.deleteById(id);
            })
        .subscribeOn(jdbcScheduler)
        .then();
  }

  private ReaderEntity requireEntity(Long id) {
    return readerRepository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Reader not found: " + id));
  }

  private Mono<ReaderEntity> getEntity(Long id) {
    return Mono.fromCallable(() -> requireEntity(id)).subscribeOn(jdbcScheduler);
  }

  private void validateEntity(ReaderEntity entity) {
    Set<ConstraintViolation<ReaderEntity>> violations = validator.validate(entity);
    if (!violations.isEmpty()) {
      String message = violations.stream().map(ConstraintViolation::getMessage).findFirst().orElse("Validation failed");
      throw new IllegalArgumentException(message);
    }
  }

  private String resolvePasswordForCreate(String rawPassword) {
    if (rawPassword == null || rawPassword.isBlank()) {
      return DEFAULT_PASSWORD;
    }
    return rawPassword;
  }

  private String resolvePasswordForUpdate(String currentPassword, String rawPassword) {
    if (rawPassword == null || rawPassword.isBlank()) {
      return currentPassword;
    }
    return rawPassword;
  }

  private Role parseRole(String roleRaw) {
    if (roleRaw == null || roleRaw.isBlank()) {
      return Role.USER;
    }
    return switch (roleRaw.trim().toUpperCase(Locale.ROOT)) {
      case "ADMIN" -> Role.ADMIN;
      case "USER", "MEMBER", "LIBRARIAN" -> Role.USER;
      default -> throw new IllegalArgumentException("Unsupported role: " + roleRaw);
    };
  }

  private ReaderDto toDto(ReaderEntity entity) {
    return new ReaderDto(entity.getId(), entity.getUsername(), entity.getRole().name(), entity.getFullName());
  }
}

