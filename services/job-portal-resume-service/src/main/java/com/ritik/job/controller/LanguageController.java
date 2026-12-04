package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.LanguageResponse;
import com.ritik.job.dto.response.ProjectResponse;
import com.ritik.job.payload.AddLanguageRequest;
import com.ritik.job.payload.AddProjectRequest;
import com.ritik.job.service.LanguageService;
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
@RequestMapping("/api/resumes/{resumeId}/languages")
public class LanguageController {

  private final LanguageService languageService;

  public LanguageController(LanguageService languageService) {
    this.languageService = languageService;
  }

  @PostMapping("/add")
  public ResponseEntity<LanguageResponse> addLanguage(
    @PathVariable Long resumeId,
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestBody @Valid AddLanguageRequest request) throws Exception {

    return ResponseEntity.ok(languageService.addLanguage(resumeId, candidateId, request));
  }

  @GetMapping
  public ResponseEntity<List<LanguageResponse>> getLanguages(
    @PathVariable Long resumeId){

    return ResponseEntity.ok(languageService.getLanguages(resumeId));
  }

  @PutMapping("/{languageId}/update")
  public ResponseEntity<LanguageResponse> updateLanguage(
    @PathVariable Long resumeId,
    @PathVariable Long languageId,
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestBody @Valid AddLanguageRequest request) throws Exception {

    return ResponseEntity.ok(languageService.updateLanguage(languageId, resumeId, candidateId, request));
  }

  @DeleteMapping("/{languageId}/delete")
  public ResponseEntity<ApiResponse> deleteLanguage(
    @PathVariable Long resumeId,
    @PathVariable Long languageId,
    @RequestHeader("X-User-Id") Long candidateId) throws Exception {

    languageService.deleteLanguage(languageId, resumeId, candidateId);
    return ResponseEntity.ok(new ApiResponse("Language deleted successfully", true));
  }
}
