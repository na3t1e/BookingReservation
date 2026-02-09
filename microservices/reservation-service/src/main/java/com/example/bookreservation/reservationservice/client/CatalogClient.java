package com.example.bookreservation.reservationservice.client;

import com.example.bookreservation.reservationservice.dto.BookAvailabilityDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "catalog-service", path = "/internal/books")
public interface CatalogClient {

  @GetMapping("/{id}")
  BookAvailabilityDto getAvailability(@PathVariable("id") Long id);

  @PostMapping("/{id}/reserve-copy")
  void reserveCopy(@PathVariable("id") Long id);

  @PostMapping("/{id}/release-copy")
  void releaseCopy(@PathVariable("id") Long id);
}

