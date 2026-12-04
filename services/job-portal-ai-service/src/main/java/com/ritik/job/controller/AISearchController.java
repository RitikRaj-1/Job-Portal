package com.ritik.job.controller;

import com.ritik.job.dto.response.JobAlertSuggestResponse;
import com.ritik.job.dto.response.SearchEnhanceResponse;
import com.ritik.job.payload.JobAlertSggestRequest;
import com.ritik.job.payload.SearchEnhanceRequest;
import com.ritik.job.service.SearchAiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/search")
public class AISearchController {

  private final SearchAiService searchAiService;

  public AISearchController(SearchAiService searchAiService) {
    this.searchAiService = searchAiService;
  }

  @PostMapping("/enhance")
  public ResponseEntity<SearchEnhanceResponse> enhanceSearch(
    @Valid @RequestBody SearchEnhanceRequest request
  ) throws Exception {
    return ResponseEntity.ok(searchAiService.enhanceSearch(request));
  }

  @PostMapping("/alert-suggestion")
  public ResponseEntity<JobAlertSuggestResponse> suggestAlertCriteria(
    @Valid @RequestBody JobAlertSggestRequest request
  ) throws Exception {
    return ResponseEntity.ok(searchAiService.suggestJobAlertCriteria(request));
  }
}
