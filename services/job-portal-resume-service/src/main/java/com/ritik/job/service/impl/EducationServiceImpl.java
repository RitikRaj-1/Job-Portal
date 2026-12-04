package com.ritik.job.service.impl;

import com.ritik.job.dto.response.EducationResponse;
import com.ritik.job.mapper.ResumeMapper;
import com.ritik.job.modal.Education;
import com.ritik.job.modal.Resume;
import com.ritik.job.payload.AddEducationRequest;
import com.ritik.job.repository.EducationRepository;
import com.ritik.job.service.EducationService;
import com.ritik.job.service.ResumeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EducationServiceImpl implements EducationService {

  private final EducationRepository educationRepository;

  private final ResumeService resumeService;

  public EducationServiceImpl(EducationRepository educationRepository, ResumeService resumeService) {
    this.educationRepository = educationRepository;
    this.resumeService = resumeService;
  }

  @Override
  public EducationResponse addEducation(Long resumeId, Long candidateId, AddEducationRequest request) throws Exception {
    Resume resume = resumeService.getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);

    Education education = Education.builder()
      .institutionName(request.getInstitutionName())
      .resume(resume)
      .degree(request.getDegree())
      .grade(request.getGrade())
      .fieldOfStudy(request.getFieldOfStudy())
      .startDate(request.getStartDate())
      .endDate(request.getEndDate())
      .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
      .description(request.getDescription())
      .isCurrentlyStudying(Boolean.TRUE.equals(request.getIsCurrentlyStudying()))
      .build();

    Education saved = educationRepository.save(education);
    return ResumeMapper.toEducationResponse(saved);
  }

  @Override
  public List<EducationResponse> getEducations(Long resumeId) {
    List<Education> educations = educationRepository.findByResume_IdOrderByDisplayOrderAsc(resumeId);
    return educations.stream().map(ResumeMapper::toEducationResponse).toList();
  }

  @Override
  public EducationResponse updateEducation(Long educationId, Long resumeId, Long candidateId, AddEducationRequest request) throws Exception {
    Education education = educationRepository.findById(educationId).orElseThrow(() -> new Exception("Education not found"));
    assertOwner(education.getResume(), candidateId);

    education.setInstitutionName(request.getInstitutionName());
    education.setDegree(request.getDegree());
    education.setFieldOfStudy(request.getFieldOfStudy());
    education.setGrade(request.getGrade());
    education.setStartDate(request.getStartDate());
    education.setEndDate(request.getEndDate());
    education.setIsCurrentlyStudying(Boolean.TRUE.equals(request.getIsCurrentlyStudying()));
    education.setDescription(request.getDescription());
    if (request.getDisplayOrder() != null) education.setDisplayOrder(request.getDisplayOrder());

    Education saved = educationRepository.save(education);
    return ResumeMapper.toEducationResponse(saved);
  }

  @Override
  public void deleteEducation(Long educationId, Long resumeId, Long candidateId) throws Exception {
    Education education = educationRepository.findById(educationId).orElseThrow(() -> new Exception("Education not found"));
    assertOwner(education.getResume(), candidateId);
    educationRepository.delete(education);
  }

  private void assertOwner(Resume resume, Long candidateId) throws Exception {
    if(!resume.getCandidateId().equals(candidateId)) {
      throw new Exception("No resume found with id");
    }
  }
}
