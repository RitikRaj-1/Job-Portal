package com.ritik.job.controller;

import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.ScreeningScoreResponse;
import com.ritik.job.dto.response.SkillsGapResponse;
import com.ritik.job.payload.CoverLetterRequest;
import com.ritik.job.payload.ScreeningScoreRequest;
import com.ritik.job.payload.SkillsGapRequest;
import com.ritik.job.service.ApplicationAiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/application")
public class AIApplicationController {

  private final ApplicationAiService applicationAiService;

  public AIApplicationController(ApplicationAiService applicationAiService) {
    this.applicationAiService = applicationAiService;
  }

  @PostMapping("/cover-letter")
  public ResponseEntity<AiTextResponse> generateCoverLetter(
    @Valid @RequestBody CoverLetterRequest request
  ) throws Exception {
    AiTextResponse response = applicationAiService.generateCoverLetter(request);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/screening-core")
  public ResponseEntity<ScreeningScoreResponse> scoreCandidate(
    @Valid @RequestBody ScreeningScoreRequest request
  ) throws Exception {
    return ResponseEntity.ok(applicationAiService.scoreCandidate(request));
  }

  @PostMapping("/skills-gap")
  public ResponseEntity<SkillsGapResponse> analyzeSkillsGap(
    @Valid @RequestBody SkillsGapRequest request
  ) throws Exception {
    return ResponseEntity.ok(applicationAiService.analyzeSkillsGap(request));
  }
}
