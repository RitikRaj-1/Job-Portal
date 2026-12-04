package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.WorkExperienceResponse;
import com.ritik.job.payload.AddWorkExperience;
import com.ritik.job.service.WorkExperienceService;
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
@RequestMapping("/api/resumes/{resumeId}/work-experience")
public class WorkExperienceController {

  private final WorkExperienceService workExperienceService;

  public WorkExperienceController(WorkExperienceService workExperienceService) {
    this.workExperienceService = workExperienceService;
  }

  @PostMapping
  public ResponseEntity<WorkExperienceResponse> createExperience(@PathVariable Long resumeId, @RequestHeader("X-User-Id") Long candidateId, @RequestBody @Valid AddWorkExperience request) throws Exception{
    return ResponseEntity.ok(workExperienceService.createWorkExperience(resumeId, candidateId, request));
  }

  @GetMapping
  public ResponseEntity<List<WorkExperienceResponse>> getWorkExperiences(@PathVariable Long resumeId) {
    return ResponseEntity.ok(workExperienceService.getWorkExperiences(resumeId));
  }

  @PutMapping("/{experienceId}")
  public ResponseEntity<WorkExperienceResponse> updateWorkExperience(@PathVariable Long resumeId,
                                                                     @PathVariable Long experienceId,
                                                                     @RequestHeader("X-User-Id") Long candidateId,
                                                                     @RequestBody @Valid AddWorkExperience request) throws Exception {
    return ResponseEntity.ok(workExperienceService.updateWorkExperience(resumeId, candidateId, experienceId, request));
  }

  @DeleteMapping("/{experienceId}/delete")
  public ResponseEntity<ApiResponse> deleteExperience(@PathVariable Long resumeId,
                                                      @PathVariable Long experienceId,
                                                      @RequestHeader("X-User-Id") Long candidateId) throws Exception {
    workExperienceService.deleteWorkExperience(resumeId, experienceId, candidateId);
    return ResponseEntity.ok(new ApiResponse("Experience deleted successfully", true));
  }
}
