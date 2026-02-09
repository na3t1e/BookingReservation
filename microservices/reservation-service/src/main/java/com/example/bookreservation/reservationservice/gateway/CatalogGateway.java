package com.example.bookreservation.reservationservice.gateway;

import com.example.bookreservation.reservationservice.client.CatalogClient;
import com.example.bookreservation.reservationservice.dto.BookAvailabilityDto;
import com.example.bookreservation.reservationservice.exception.BusinessException;
import com.example.bookreservation.reservationservice.exception.NotFoundException;
import com.example.bookreservation.reservationservice.exception.RemoteServiceException;
import feign.FeignException;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class CatalogGateway {

  private final CatalogClient catalogClient;
  private final CircuitBreaker circuitBreaker;

  public CatalogGateway(
      CatalogClient catalogClient,
      CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
    this.catalogClient = catalogClient;
    this.circuitBreaker = circuitBreakerFactory.create("catalogService");
  }

  public BookAvailabilityDto getAvailability(Long bookId) {
    return circuitBreaker.run(
        () -> catalogClient.getAvailability(bookId),
        throwable -> {
          throw mapCatalogException(throwable, bookId);
        });
  }

  public void reserveCopy(Long bookId) {
    circuitBreaker.run(
        () -> {
          catalogClient.reserveCopy(bookId);
          return null;
        },
        throwable -> {
          throw mapCatalogException(throwable, bookId);
        });
  }

  public void releaseCopy(Long bookId) {
    circuitBreaker.run(
        () -> {
          catalogClient.releaseCopy(bookId);
          return null;
        },
        throwable -> {
          throw mapCatalogException(throwable, bookId);
        });
  }

  private RuntimeException mapCatalogException(Throwable throwable, Long bookId) {
    if (throwable instanceof FeignException.NotFound) {
      return new NotFoundException("Book not found: " + bookId);
    }
    if (throwable instanceof FeignException.Conflict) {
      return new BusinessException("No available copies for book: " + bookId, HttpStatus.CONFLICT);
    }
    if (throwable instanceof FeignException.BadRequest) {
      return new BusinessException("Catalog request rejected", HttpStatus.BAD_REQUEST);
    }
    return new RemoteServiceException("Catalog service is unavailable");
  }
}

