package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.JobTagResponse;
import com.ritik.job.payload.JobTagRequest;
import com.ritik.job.service.JobTagService;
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
@RequestMapping("/api/job-tag")
public class JobTagController {

  private final JobTagService jobTagService;

  public JobTagController(JobTagService jobTagService) {
    this.jobTagService = jobTagService;
  }

  @PostMapping("/create")
  public ResponseEntity<JobTagResponse> creaetJobTag(
    @RequestBody @Valid JobTagRequest request
    ) throws Exception {
    return ResponseEntity.status(HttpStatus.CREATED).body(jobTagService.createTag(request));
  }

  @GetMapping("/fetchAll")
  public ResponseEntity<List<JobTagResponse>> getAllTags() {
    return ResponseEntity.ok(jobTagService.getAllTags());
  }

  @GetMapping("/{id}")
  public ResponseEntity<JobTagResponse> getTagById(@PathVariable Long id) throws Exception {
    return ResponseEntity.ok(jobTagService.getById(id));
  }

  @PutMapping("/{id}/update")
  public ResponseEntity<JobTagResponse> updateTag(@PathVariable Long id, @RequestBody @Valid JobTagRequest jobTagRequest) throws Exception {
    return ResponseEntity.ok(jobTagService.updateTag(id, jobTagRequest));
  }

  @DeleteMapping("/{id}/delete")
  public ResponseEntity<ApiResponse> deleteTag(@PathVariable Long id) throws Exception {
    jobTagService.deleteTag(id);
    return ResponseEntity.ok(new ApiResponse("Tag deleted Successfully", true));
  }
}
