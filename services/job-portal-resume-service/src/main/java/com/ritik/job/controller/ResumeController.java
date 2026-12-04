package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.PersonalInfoResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.payload.CreateResumeRequest;
import com.ritik.job.service.ResumeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

  private final ResumeService resumeService;

  public ResumeController(ResumeService resumeService) {
    this.resumeService = resumeService;
  }

  @PostMapping("/create")
  public ResponseEntity<ResumeResponse> createResume(@RequestHeader("X-User-Id") Long candidateId, @RequestBody @Valid CreateResumeRequest resumeRequest) {
    return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.createResume(candidateId, resumeRequest));
  }

  @GetMapping("/{resumeId}/resumeById")
  public ResponseEntity<ResumeResponse> getResumeById(@RequestHeader("X-User-Id") Long candidateId, @PathVariable Long resumeId) throws Exception {
    return ResponseEntity.ok(resumeService.getResumeById(resumeId, candidateId));
  }

  @GetMapping("/my-resumes")
  public ResponseEntity<List<ResumeResponse>> getMyResumes(@RequestHeader("X-User-Id") Long candidateId) {
    return ResponseEntity.ok(resumeService.getMyResumes(candidateId));
  }

  @PutMapping("/{resumeId}/personal-info")
  public ResponseEntity<ResumeResponse> updatePersonalInfo(@PathVariable Long resumeId, @RequestHeader("X-User-Id") Long candidateId, @RequestBody @Valid PersonalInfoResponse request) throws Exception {
    return ResponseEntity.ok(resumeService.updatePersonalInfo(resumeId, candidateId, request));
  }

  @PutMapping("/{resumeId}/summary")
  public ResponseEntity<ResumeResponse> updateSummary(@PathVariable Long resumeId, @RequestHeader("X-User-Id") Long candidateId, @RequestParam String summary) throws Exception {
    return ResponseEntity.ok(resumeService.updateSummary(resumeId, candidateId, summary));
  }

  @PatchMapping("/{resumeId}/set-default")
  public ResponseEntity<ResumeResponse> setDefaultResume(@PathVariable Long resumeId, @RequestHeader("X-User-Id") Long candidateId) throws Exception {
    return ResponseEntity.ok(resumeService.setDefaultResume(resumeId, candidateId));
  }

  @DeleteMapping("/{resumeId}/delete-resume")
  public ResponseEntity<ApiResponse> deleteResume(@PathVariable Long resumeId, @RequestHeader("X-User-Id") Long candidateId) throws Exception {
    resumeService.deleteResume(resumeId, candidateId);
    return ResponseEntity.ok(new ApiResponse("Resume deleted successfully", true));
  }
}
