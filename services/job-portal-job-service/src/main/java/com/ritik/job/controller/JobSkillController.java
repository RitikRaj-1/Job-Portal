package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.JobSkillResponse;
import com.ritik.job.payload.JobSkillRequest;
import com.ritik.job.service.JobSkillService;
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
@RequestMapping("/api/job-skills")
public class JobSkillController {

  private final JobSkillService jobSkillService;

  public JobSkillController(JobSkillService jobSkillService) {
    this.jobSkillService = jobSkillService;
  }

  @PostMapping("/create")
  public ResponseEntity<JobSkillResponse> createJobSkill(@RequestBody @Valid JobSkillRequest jobSkillRequest) throws Exception {
    return ResponseEntity.status(HttpStatus.CREATED).body(jobSkillService.createSkill(jobSkillRequest));
  }

  @GetMapping("/fetchAll")
  public ResponseEntity<List<JobSkillResponse>> getAllSkills() {
    return ResponseEntity.ok(jobSkillService.getAllSkills());
  }

  @GetMapping("/{id}")
  public ResponseEntity<JobSkillResponse> getSkillById(
    @PathVariable Long id) throws Exception {

    return ResponseEntity.ok(jobSkillService.getSkillById(id));
  }

  @PutMapping("/{id}/update")
  public ResponseEntity<JobSkillResponse> updateSkill(
    @PathVariable Long id,
    @RequestBody @Valid JobSkillRequest req)
    throws Exception {

    return ResponseEntity.ok(jobSkillService.updateSkill(id, req));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse> deleteSkill(@PathVariable Long id) throws Exception {
    jobSkillService.deleteSkill(id);
    return ResponseEntity.ok(new ApiResponse("Skill deleted successfully", true));
  }
}
