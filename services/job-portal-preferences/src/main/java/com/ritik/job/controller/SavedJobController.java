package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.SavedJobResponse;
import com.ritik.job.payload.SavedJobRequest;
import com.ritik.job.service.SavedJobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/preferences/saved-jobs")
public class SavedJobController {

  private final SavedJobService savedJobService;

  public SavedJobController(SavedJobService savedJobService) {
    this.savedJobService = savedJobService;
  }

  @PostMapping("/save")
  public ResponseEntity<SavedJobResponse> savedJob(
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestBody SavedJobRequest request
    ) throws Exception {

    return ResponseEntity.ok(savedJobService.saveJob(candidateId, request));
  }

  @GetMapping
  public ResponseEntity<List<SavedJobResponse>> getMySavedJob(
    @RequestHeader("X-User-Id") Long candidateId) throws Exception {

    return ResponseEntity.ok(savedJobService.getSavedJob(candidateId));
  }

  @GetMapping("/check")
  public ResponseEntity<Boolean> isSaved(
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestParam Long jobId) throws Exception {

    return ResponseEntity.ok(savedJobService.isSaved(candidateId, jobId));
  }

  @DeleteMapping("/{savedJobId}/unsave")
  public ResponseEntity<ApiResponse> unsaveJob(
    @PathVariable Long savedJobId,
    @RequestHeader("X-User-Id") Long candidateId) throws Exception {

    savedJobService.unsaveJob(candidateId, savedJobId);
    return ResponseEntity.ok(new ApiResponse("Job unsaved from saved List", true));
  }
}
