package com.ritik.job.controller;

import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.SalaryRangeResponse;
import com.ritik.job.payload.JobDescriptionRequest;
import com.ritik.job.payload.SalaryRangeRequest;
import com.ritik.job.service.JobAiService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/job")
public class AIJobController {

  private final JobAiService jobAiService;

  public AIJobController(JobAiService jobAiService) {
    this.jobAiService = jobAiService;
  }

  @PostMapping("/describe")
  public ResponseEntity<AiTextResponse> generateJobDescription(
    @Valid @RequestBody JobDescriptionRequest request
  ) throws Exception {
    AiTextResponse response = jobAiService.generateJobDescription(request);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/requirements")
  public ResponseEntity<AiTextResponse> generateJobRequirements(
    @RequestParam String title,
    @RequestParam(required = false) String category
  ) throws Exception {
    AiTextResponse response = jobAiService.generateJobRequirements(title, category);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/salary-suggestion")
  public ResponseEntity<SalaryRangeResponse> suggestSalary(
    @Valid @RequestBody SalaryRangeRequest request
  ) throws Exception {
    SalaryRangeResponse response = jobAiService.suggestSalaryRange(request);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/skills-recommendation")
  public ResponseEntity<AiTextResponse> recommendSkills(
    @RequestParam String title,
    @RequestParam(required = false) String description
  ) throws Exception {
    AiTextResponse response = jobAiService.recommendSkillsForJob(title, description);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/responsibilities")
  public ResponseEntity<AiTextResponse> generateResponsibilities(
    @RequestParam String title,
    @RequestParam(required = false) String category
  ) throws Exception {
    AiTextResponse response = jobAiService.generateJobResponsibilities(title, category);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/benefits")
  public ResponseEntity<AiTextResponse> generateBenefits(
    @RequestParam String title,
    @RequestParam(required = false) String category,
    @RequestParam(required = false) String jobType
  ) throws Exception {
    AiTextResponse response = jobAiService.generateJobBenefits(title, category, jobType);
    return ResponseEntity.ok(response);
  }

  @GetMapping("/tags-recommendation")
  public ResponseEntity<AiTextResponse> recommendTags(
    @RequestParam String title,
    @RequestParam(required = false) String description
  ) throws Exception {
    AiTextResponse response = jobAiService.recommentTagsForJob(title, description);
    return ResponseEntity.ok(response);
  }
}
