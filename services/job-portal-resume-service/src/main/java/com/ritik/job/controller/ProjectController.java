package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.ProjectResponse;
import com.ritik.job.payload.AddEducationRequest;
import com.ritik.job.payload.AddProjectRequest;
import com.ritik.job.service.ProjectService;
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
@RequestMapping("/api/resumes/{resumeId}/projects")
public class ProjectController {

  private final ProjectService projectService;

  public ProjectController(ProjectService projectService) {
    this.projectService = projectService;
  }

  @PostMapping("/add")
  public ResponseEntity<ProjectResponse> addProject(
    @PathVariable Long resumeId,
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestBody @Valid AddProjectRequest request) throws Exception {

    return ResponseEntity.ok(projectService.addProject(resumeId, candidateId, request));
  }

  @GetMapping
  public ResponseEntity<List<ProjectResponse>> getProjects(
    @PathVariable Long resumeId){

    return ResponseEntity.ok(projectService.getProjects(resumeId));
  }

  @PutMapping("/{projectId}/update")
  public ResponseEntity<ProjectResponse> updateProject(
    @PathVariable Long resumeId,
    @PathVariable Long projectId,
    @RequestHeader("X-User-Id") Long candidateId,
    @RequestBody @Valid AddProjectRequest request) throws Exception {

    return ResponseEntity.ok(projectService.updateProject(projectId, resumeId, candidateId, request));
  }

  @DeleteMapping("/{projectId}/delete")
  public ResponseEntity<ApiResponse> deleteProject(
    @PathVariable Long resumeId,
    @PathVariable Long projectId,
    @RequestHeader("X-User-Id") Long candidateId) throws Exception {

    projectService.deleteProject(projectId, resumeId, candidateId);
    return ResponseEntity.ok(new ApiResponse("Project deleted successfully", true));
  }
}
