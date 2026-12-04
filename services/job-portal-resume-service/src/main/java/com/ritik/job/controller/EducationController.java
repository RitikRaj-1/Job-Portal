package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.EducationResponse;
import com.ritik.job.payload.AddEducationRequest;
import com.ritik.job.service.EducationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/resumes/{resumeId}/educations")
public class EducationController {

  private final EducationService educationService;

  public EducationController(EducationService educationService) {
    this.educationService = educationService;
  }

  @GetMapping
  public ResponseEntity<List<EducationResponse>> getEducations(
    @PathVariable Long resumeId) {

    return ResponseEntity.ok(educationService.getEducations(resumeId));
  }

  @PostMapping("/add")
  public ResponseEntity<EducationResponse> addEducation(
    @PathVariable Long resumeId,
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestBody @Valid AddEducationRequest request) throws Exception {
    return ResponseEntity.ok(educationService.addEducation(resumeId, candidateId, request));
  }

  @PutMapping("/{educationId}/update")
  public ResponseEntity<EducationResponse> updateEducation(
    @PathVariable Long resumeId,
    @PathVariable Long educationId,
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestBody @Valid AddEducationRequest request) throws Exception {

    return ResponseEntity.ok(educationService.updateEducation(educationId, resumeId, candidateId, request));
  }

  @DeleteMapping("/{educationId}/delete")
  public ResponseEntity<ApiResponse> deleteEducation(
    @PathVariable Long resumeId,
    @PathVariable Long educationId,
    @RequestHeader("X-User-Id") Long candidateId) throws Exception {

    educationService.deleteEducation(educationId, resumeId, candidateId);
    return ResponseEntity.ok(new ApiResponse("Education deleted successfully", true));
  }
}
