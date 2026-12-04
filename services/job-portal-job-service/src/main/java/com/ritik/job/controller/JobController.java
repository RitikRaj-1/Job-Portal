package com.ritik.job.controller;

import com.ritik.job.dto.request.JobRequest;
import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.payload.JobSearchRequest;
import com.ritik.job.service.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

  private final JobService jobService;

  public JobController(JobService jobService) {
    this.jobService = jobService;
  }

  @PostMapping("/create")
  public ResponseEntity<JobResponse> createJob(@RequestHeader("X-User-id") Long employerId, @RequestBody JobRequest request) throws Exception {
    JobResponse response = jobService.createJob(employerId, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<JobResponse> getJobById(@PathVariable Long id) throws Exception {
    return ResponseEntity.ok(jobService.getJobById(id));
  }

  @GetMapping("/search")
  public ResponseEntity<List<JobResponse>> searchJobs(@ModelAttribute JobSearchRequest jobSearchRequest) {
    // Implementation for searching jobs
    return ResponseEntity.ok(jobService.getJobs(jobSearchRequest));
  }

  @GetMapping("/company/{companyId}")
  public ResponseEntity<List<JobResponse>> getJobsByCompany(@PathVariable Long companyId) {
    List<JobResponse> jobs = jobService.getJobsByCompany(companyId);
    return ResponseEntity.ok(jobs);
  }

  @GetMapping("/admin")
  public ResponseEntity<List<JobResponse>> getAllJobsAdmin() {
    List<JobResponse> jobs = jobService.getAllJobsAdmin();
    return ResponseEntity.ok(jobs);
  }

  @PutMapping("/{id}/update")
  public ResponseEntity<JobResponse> updateJob(@PathVariable Long id, @RequestHeader("X-User-id") Long employerId, @RequestBody JobRequest request) throws Exception {
    JobResponse response = jobService.updateJob(id, employerId, request);
    return ResponseEntity.ok(response);
  }

  @PatchMapping("/{id}/publish")
  public ResponseEntity<JobResponse> publishJob(@PathVariable Long id, @RequestHeader("X-User-id") Long employerId) throws Exception {
    JobResponse response = jobService.publishJob(id, employerId);
    return ResponseEntity.ok(response);
  }

  @PatchMapping("/{id}/close")
  public ResponseEntity<JobResponse> closeJob(@PathVariable Long id, @RequestHeader("X-User-id") Long employerId) throws Exception {
    JobResponse response = jobService.closeJob(id, employerId);
    return ResponseEntity.ok(response);
  }

  @DeleteMapping("/{id}/delete")
  public ResponseEntity<ApiResponse> deleteJob(@PathVariable Long id, @RequestHeader("X-User-id") Long employerId) throws Exception {
    jobService.deleteJob(id, employerId);
    return ResponseEntity.ok(new ApiResponse("Job deleted successfully", true));
  }
}
