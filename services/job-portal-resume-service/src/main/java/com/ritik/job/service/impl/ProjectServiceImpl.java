package com.ritik.job.service.impl;

import com.ritik.job.dto.response.ProjectResponse;
import com.ritik.job.mapper.ResumeMapper;
import com.ritik.job.modal.Project;
import com.ritik.job.modal.Resume;
import com.ritik.job.payload.AddProjectRequest;
import com.ritik.job.repository.ProjectRepository;
import com.ritik.job.service.ProjectService;
import com.ritik.job.service.ResumeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

  private final ProjectRepository projectRepository;

  private final ResumeService resumeService;

  public ProjectServiceImpl(ProjectRepository projectRepository, ResumeService resumeService) {
    this.projectRepository = projectRepository;
    this.resumeService = resumeService;
  }

  @Override
  public ProjectResponse addProject(Long resumeId, Long candidateId, AddProjectRequest request) throws Exception {
    Resume resume = resumeService.getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);

    Project project = Project.builder()
      .resume(resume)
      .title(request.getTitle())
      .description(request.getDescription())
      .technologies(request.getTechnologies() != null ? request.getTechnologies() : List.of())
      .projectUrl(request.getProjectUrl())
      .sourceCodeUrl(request.getSourceCodeUrl())
      .startDate(request.getStartDate())
      .endDate(request.getEndDate())
      .isOngoing(Boolean.TRUE.equals(request.getIsOngoing()))
      .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
      .build();

    Project saved = projectRepository.save(project);
    return ResumeMapper.toProjectResponse(saved);
  }

  @Override
  public ProjectResponse updateProject(Long projectId, Long resumeId, Long candidateId, AddProjectRequest request) throws Exception {
    Project project = projectRepository.findById(projectId).orElseThrow(() -> new Exception("Project not found!"));
    assertOwner(project.getResume(), candidateId);

    project.setTitle(request.getTitle());
    project.setDescription(request.getDescription());
    if (request.getTechnologies() != null) project.setTechnologies(request.getTechnologies());
    project.setProjectUrl(request.getProjectUrl());
    project.setSourceCodeUrl(request.getSourceCodeUrl());
    project.setStartDate(request.getStartDate());
    project.setEndDate(request.getEndDate());
    project.setIsOngoing(Boolean.TRUE.equals(request.getIsOngoing()));
    if (request.getDisplayOrder() != null) project.setDisplayOrder(request.getDisplayOrder());

    Project saved = projectRepository.save(project);
    return ResumeMapper.toProjectResponse(saved);
  }

  @Override
  public List<ProjectResponse> getProjects(Long resumeId) {
    return projectRepository.findByResume_IdOrderByDisplayOrderAsc(resumeId).stream().map(ResumeMapper::toProjectResponse).toList();
  }

  @Override
  public void deleteProject(Long projectId, Long resumeId, Long candidateId) throws Exception {
    Project project = projectRepository.findById(projectId).orElseThrow(() -> new Exception("Project not found!"));
    assertOwner(project.getResume(), candidateId);
    projectRepository.delete(project);
  }

  private void assertOwner(Resume resume, Long candidateId) throws Exception {
    if(!resume.getCandidateId().equals(candidateId)) {
      throw new Exception("No resume found with id");
    }
  }
}
