package com.example.bookreservation.readerservice.controller;

import com.example.bookreservation.readerservice.dto.ReaderSummaryDto;
import com.example.bookreservation.readerservice.service.ReaderAppService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/internal/readers")
public class InternalReaderController {

  private final ReaderAppService readerAppService;

  public InternalReaderController(ReaderAppService readerAppService) {
    this.readerAppService = readerAppService;
  }

  @GetMapping("/{id}")
  public Mono<ReaderSummaryDto> getSummary(@PathVariable Long id) {
    return readerAppService.getSummary(id);
  }

  @GetMapping("/{id}/exists")
  public Mono<Map<String, Boolean>> exists(@PathVariable Long id) {
    return readerAppService.exists(id).map(exists -> Map.of("exists", exists));
  }

  @GetMapping("/{id}/admin")
  public Mono<Map<String, Boolean>> isAdmin(@PathVariable Long id) {
    return readerAppService.isAdmin(id).map(isAdmin -> Map.of("admin", isAdmin));
  }
}

