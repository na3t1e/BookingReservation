package com.example.bookreservation.reservationservice.client;

import com.example.bookreservation.reservationservice.dto.ReaderSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "reader-service", path = "/internal/readers")
public interface ReaderClient {

  @GetMapping("/{id}")
  ReaderSummaryDto getReader(@PathVariable("id") Long id);
}

