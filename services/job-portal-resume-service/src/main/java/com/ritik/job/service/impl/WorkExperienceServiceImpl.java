package com.ritik.job.service.impl;

import com.ritik.job.dto.response.WorkExperienceResponse;
import com.ritik.job.mapper.WorkExperienceMapper;
import com.ritik.job.modal.Resume;
import com.ritik.job.modal.WorkExperience;
import com.ritik.job.payload.AddWorkExperience;
import com.ritik.job.repository.WorkExperienceRepository;
import com.ritik.job.service.ResumeService;
import com.ritik.job.service.WorkExperienceService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class WorkExperienceServiceImpl implements WorkExperienceService {

  private final WorkExperienceRepository workExperienceRepository;

  private final ResumeService resumeService;

  public WorkExperienceServiceImpl(WorkExperienceRepository workExperienceRepository, ResumeService resumeService) {
    this.workExperienceRepository = workExperienceRepository;
    this.resumeService = resumeService;
  }

  @Override
  public WorkExperienceResponse createWorkExperience(Long resumeId, Long candidateId, AddWorkExperience request) throws Exception {
    Resume resume = resumeService.getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);
    WorkExperience workExperience = WorkExperience.builder()
      .resume(resume)
      .companyName(request.getCompanyName())
      .companyLogoUrl(request.getCompanyLogoUrl())
      .jobTitle(request.getJobTitle())
      .location(request.getLocation())
      .description(request.getDescription())
      .employmentType(request.getEmploymentType())
      .startDate(request.getStartDate())
      .endDate(request.getEndDate())
      .technologies(request.getTechnologies() != null ?  request.getTechnologies() : List.of())
      .isCurrentJob(Boolean.TRUE.equals(request.getIsCurrentJob()))
      .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
      .build();

    WorkExperience saved = workExperienceRepository.save(workExperience);
    return WorkExperienceMapper.toWorkExperienceResponse(saved);
  }

  @Override
  public List<WorkExperienceResponse> getWorkExperiences(Long resumeId) {
    List<WorkExperience> workExperience = workExperienceRepository.findByResume_IdOrderByDisplayOrderAsc(resumeId);
    return workExperience.stream().map(WorkExperienceMapper::toWorkExperienceResponse).toList();
  }

  @Override
  public WorkExperienceResponse updateWorkExperience(Long resumeId, Long candidateId, Long workExperienceId, AddWorkExperience request) throws Exception {
    WorkExperience workExperience = getWorkExperienceEntity(workExperienceId);
    assertOwner(workExperience.getResume(), candidateId);
    workExperience.setCompanyName(request.getCompanyName());
    workExperience.setCompanyLogoUrl(request.getCompanyLogoUrl());
    workExperience.setJobTitle(request.getJobTitle());
    workExperience.setLocation(request.getLocation());
    workExperience.setDescription(request.getDescription());
    workExperience.setEmploymentType(request.getEmploymentType());
    workExperience.setStartDate(request.getStartDate());
    workExperience.setEndDate(request.getEndDate());
    workExperience.setIsCurrentJob(Boolean.TRUE.equals(request.getIsCurrentJob()));
    if(request.getTechnologies() != null) workExperience.setTechnologies(request.getTechnologies());
    if(request.getDisplayOrder() != null) workExperience.setDisplayOrder(request.getDisplayOrder());
    WorkExperience saved = workExperienceRepository.save(workExperience);
    return WorkExperienceMapper.toWorkExperienceResponse(saved);
  }

  @Override
  public void deleteWorkExperience(Long resumeId, Long workExperienceId, Long candidateId) throws Exception {
    WorkExperience workExperience = getWorkExperienceEntity(workExperienceId);
    assertOwner(workExperience.getResume(), candidateId);
    workExperienceRepository.delete(workExperience);
  }

  @Override
  public WorkExperience getWorkExperienceEntity(Long workExperienceId) throws Exception {
    return workExperienceRepository.findById(workExperienceId).orElseThrow(() -> new Exception("No such work experience found!"));
  }

  private void assertOwner(Resume resume, Long candidateId) throws Exception {
    if(!resume.getCandidateId().equals(candidateId)) {
      throw new Exception("No resume found with id");
    }
  }
}
