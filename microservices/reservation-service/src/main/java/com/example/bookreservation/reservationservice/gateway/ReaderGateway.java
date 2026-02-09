package com.example.bookreservation.reservationservice.gateway;

import com.example.bookreservation.reservationservice.client.ReaderClient;
import com.example.bookreservation.reservationservice.dto.ReaderSummaryDto;
import com.example.bookreservation.reservationservice.exception.BusinessException;
import com.example.bookreservation.reservationservice.exception.NotFoundException;
import com.example.bookreservation.reservationservice.exception.RemoteServiceException;
import feign.FeignException;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ReaderGateway {

  private final ReaderClient readerClient;
  private final CircuitBreaker circuitBreaker;

  public ReaderGateway(
      ReaderClient readerClient,
      CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
    this.readerClient = readerClient;
    this.circuitBreaker = circuitBreakerFactory.create("readerService");
  }

  public ReaderSummaryDto getReader(Long readerId) {
    return circuitBreaker.run(
        () -> readerClient.getReader(readerId),
        throwable -> {
          throw mapReaderException(throwable, readerId);
        });
  }

  public boolean isAdmin(Long readerId) {
    ReaderSummaryDto summary = getReader(readerId);
    return "ADMIN".equalsIgnoreCase(summary.role());
  }

  private RuntimeException mapReaderException(Throwable throwable, Long readerId) {
    if (throwable instanceof FeignException.NotFound) {
      return new NotFoundException("Reader not found: " + readerId);
    }
    if (throwable instanceof FeignException.BadRequest) {
      return new BusinessException("Reader request rejected", HttpStatus.BAD_REQUEST);
    }
    return new RemoteServiceException("Reader service is unavailable");
  }
}

