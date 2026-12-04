package com.ritik.job.service;

import com.ritik.job.dto.response.ProjectResponse;
import com.ritik.job.payload.AddProjectRequest;

import java.util.List;

public interface ProjectService {

  ProjectResponse addProject(Long resumeId, Long candidateId, AddProjectRequest request) throws Exception;

  ProjectResponse updateProject(Long projectId, Long resumeId, Long candidateId, AddProjectRequest request) throws Exception;

  List<ProjectResponse> getProjects(Long resumeId);

  void deleteProject(Long projectId, Long resumeId, Long candidateId) throws Exception;
}
