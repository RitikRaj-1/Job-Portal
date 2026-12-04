package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.JobCategoryResponse;
import com.ritik.job.payload.JobCategoryRequest;
import com.ritik.job.service.JobCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/job-categories")
public class JobCategoryController {

  private final JobCategoryService jobCategoryService;

  public JobCategoryController(JobCategoryService jobCategoryService) {
    this.jobCategoryService = jobCategoryService;
  }

  @PostMapping("/create")
  public ResponseEntity<JobCategoryResponse> createCategory(
    @RequestBody @Valid JobCategoryRequest jobCategoryRequest
    ) throws Exception {
    return ResponseEntity.status(HttpStatus.CREATED).body(jobCategoryService.createJobCategory(jobCategoryRequest));
  }

  @GetMapping("/fetchAll")
  public ResponseEntity<List<JobCategoryResponse>> getAllCategories() {
    return ResponseEntity.ok(jobCategoryService.getAllJobCategories());
  }

  @GetMapping("/{id}")
  public ResponseEntity<JobCategoryResponse> getCategoryById(@PathVariable Long id) throws Exception {
    return ResponseEntity.ok(jobCategoryService.getJobCategoryById(id));
  }

  @PutMapping("/{id}/update")
  public ResponseEntity<JobCategoryResponse> updateCategory(@PathVariable Long id, @RequestBody @Valid JobCategoryRequest jobCategoryRequest) throws Exception {
    return ResponseEntity.ok(jobCategoryService.updateJobCategory(id, jobCategoryRequest));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse> deleteCategory(@PathVariable Long id) throws Exception {
    jobCategoryService.deleteJobCategory(id);
    return ResponseEntity.ok(new ApiResponse("Category created successfully", true));
  }
}
