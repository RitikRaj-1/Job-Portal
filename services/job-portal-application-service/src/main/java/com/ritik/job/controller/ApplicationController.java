package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.ApplicationResponse;
import com.ritik.job.payload.CompanyApplicationFilterRequest;
import com.ritik.job.payload.CreateApplicationRequest;
import com.ritik.job.payload.UpdateApplicationStatusRequest;
import com.ritik.job.payload.WithdrawApplicationRequest;
import com.ritik.job.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

  private final ApplicationService applicationService;

  public ApplicationController(ApplicationService applicationService) {
    this.applicationService = applicationService;
  }

  @PostMapping("/add")
  public ResponseEntity<ApplicationResponse> createApplication(@RequestHeader("X-User-ID") Long candidateId, @RequestBody @Valid CreateApplicationRequest request) throws Exception {
    return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.createApplication(candidateId, request));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ApplicationResponse> getApplicationById(@PathVariable("id") Long applicationId) throws Exception {
    return ResponseEntity.ok().body(applicationService.getApplicationById(applicationId));
  }

  @GetMapping("/my-applications")
  public ResponseEntity<List<ApplicationResponse>> getMyApplications(@RequestHeader("X-User-ID") Long candidateId) throws Exception {
    return ResponseEntity.ok().body(applicationService.getMyApplications(candidateId));
  }

  @GetMapping("/job/{jobId}")
  public ResponseEntity<List<ApplicationResponse>> getApplicationsForJob(@PathVariable("jobId") Long jobId) throws Exception {
    return ResponseEntity.ok().body(applicationService.getApplicationsForJob(jobId));
  }

  @GetMapping("/company")
  public ResponseEntity<List<ApplicationResponse>> getApplicationsForCompany(@RequestHeader("X-User-ID") Long candidateId, @ModelAttribute CompanyApplicationFilterRequest request) throws Exception {
    return ResponseEntity.ok().body(applicationService.getApplicationsForCompany(candidateId, request));
  }

  @PatchMapping("/{applicationId}/withdraw")
  public ResponseEntity<ApplicationResponse> withdrawApplication(@PathVariable("applicationId") Long applicationId, @RequestHeader("X-User-ID") Long candidateId, @RequestBody @Valid WithdrawApplicationRequest request) throws Exception {
    return ResponseEntity.ok().body(applicationService.withdraw(applicationId, candidateId, request));
  }

  @PatchMapping("/{applicationId}/update-status")
  public ResponseEntity<ApplicationResponse> updateApplicationStatus(@PathVariable("applicationId") Long applicationId, @RequestHeader("X-User-ID") Long employerId, @RequestBody @Valid UpdateApplicationStatusRequest request) throws Exception {
    return ResponseEntity.ok().body(applicationService.updateApplication(applicationId, employerId, request.getStatus()));
  }

  @PatchMapping("/{applicationId}/toggle-star")
  public ResponseEntity<ApplicationResponse> toggleStar(@PathVariable("applicationId") Long applicationId, @RequestHeader("X-User-ID") Long employerId) throws Exception {
    return ResponseEntity.ok().body(applicationService.toggleStar(applicationId, employerId));
  }

  @DeleteMapping("/{applicationId}/delete")
  public ResponseEntity<ApiResponse> deleteApplication(@PathVariable("applicationId") Long applicationId, @RequestHeader("X-User-ID") Long candidateId) throws Exception {
    applicationService.deleteApplication(candidateId, applicationId, new WithdrawApplicationRequest());
    return ResponseEntity.ok().body(new ApiResponse("Application deleted successfully", true));
  }
}
