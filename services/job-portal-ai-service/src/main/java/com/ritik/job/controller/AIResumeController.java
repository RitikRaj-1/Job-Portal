package com.ritik.job.controller;

import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.CareerFeedbackResponse;
import com.ritik.job.dto.response.ResumeImprovementResponse;
import com.ritik.job.dto.response.WorkExperienceBulletResponse;
import com.ritik.job.payload.CareerFeedbackRequest;
import com.ritik.job.payload.ResumeImprovementRequest;
import com.ritik.job.payload.ResumeSummaryRequest;
import com.ritik.job.payload.WorkExperienceBulletRequest;
import com.ritik.job.service.ResumeAIService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/resume")
public class AIResumeController {

  private final ResumeAIService resumeAIService;

  public AIResumeController(ResumeAIService resumeAIService) {
    this.resumeAIService = resumeAIService;
  }

  @PostMapping("/summary")
  public ResponseEntity<AiTextResponse> generateSummary(
    @RequestBody ResumeSummaryRequest resumeSummaryRequest
    ) throws Exception {

    AiTextResponse response = resumeAIService.generateProfessionalSummary(resumeSummaryRequest);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/experience-bullets")
  public ResponseEntity<WorkExperienceBulletResponse> generateBullets(
    @Valid @RequestBody WorkExperienceBulletRequest request) throws Exception {
    WorkExperienceBulletResponse response =
      resumeAIService.generateWorkExperienceBullet(request);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/improvements")
  public ResponseEntity<ResumeImprovementResponse> getImprovements(
    @Valid @RequestBody ResumeImprovementRequest request) throws Exception {
    ResumeImprovementResponse response =
       resumeAIService.getResumeImprovementTips(request);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/career-feedback")
  public ResponseEntity<CareerFeedbackResponse> getCareerFeedbacks(
    @Valid @RequestBody CareerFeedbackRequest request) throws Exception {
    CareerFeedbackResponse response =
      resumeAIService.getCareerFeedback(request);
    return ResponseEntity.ok(response);
  }
}
