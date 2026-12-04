package com.ritik.job.service.impl;

import com.ritik.job.dto.response.EducationResponse;
import com.ritik.job.dto.response.LanguageResponse;
import com.ritik.job.dto.response.PersonalInfoResponse;
import com.ritik.job.dto.response.ProjectResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.dto.response.ResumeSkillResponse;
import com.ritik.job.dto.response.WorkExperienceResponse;
import com.ritik.job.mapper.ResumeMapper;
import com.ritik.job.mapper.WorkExperienceMapper;
import com.ritik.job.modal.PersonalInfo;
import com.ritik.job.modal.Resume;
import com.ritik.job.payload.CreateResumeRequest;
import com.ritik.job.repository.EducationRepository;
import com.ritik.job.repository.LanguageRepository;
import com.ritik.job.repository.ProjectRepository;
import com.ritik.job.repository.ResumeRepository;
import com.ritik.job.repository.ResumeSkillRepository;
import com.ritik.job.repository.WorkExperienceRepository;
import com.ritik.job.service.ResumeService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ResumeServiceImpl implements ResumeService {

  private final ResumeRepository resumeRepository;

  private final WorkExperienceRepository workExperienceRepository;

  private final EducationRepository educationRepository;

  private final ProjectRepository projectRepository;

  private final LanguageRepository languageRepository;

  private final ResumeSkillRepository resumeSkillRepository;

  public ResumeServiceImpl(ResumeRepository resumeRepository, WorkExperienceRepository workExperienceRepository, EducationRepository educationRepository, ProjectRepository projectRepository, LanguageRepository languageRepository, ResumeSkillRepository resumeSkillRepository) {
    this.resumeRepository = resumeRepository;
    this.workExperienceRepository = workExperienceRepository;
    this.educationRepository = educationRepository;
    this.projectRepository = projectRepository;
    this.languageRepository = languageRepository;
    this.resumeSkillRepository = resumeSkillRepository;
  }

  @Override
  public ResumeResponse createResume(Long candidateId, CreateResumeRequest request) {
    if(Boolean.TRUE.equals(request.getIsDefault())) {
      resumeRepository.findByCandidateIdAndIsDefaultTrue(candidateId).ifPresent(existing -> {
        existing.setIsDefault(false);
        resumeRepository.save(existing);
      });
    }

    Resume resume = Resume.builder()
      .candidateId(candidateId)
      .title(request.getTitle())
      .template(request.getTemplate())
      .visibility(request.getVisibility())
      .isDefault(Boolean.TRUE.equals(request.getIsDefault()))
      .isActive(true)
      .build();

    Resume saved = resumeRepository.save(resume);
    return buildFullResponse(saved);
  }

  @Override
  public ResumeResponse getResumeById(Long resumeId, Long candidateId) throws Exception {
    Resume resume = getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);
    return buildFullResponse(resume);
  }

  @Override
  public List<ResumeResponse> getMyResumes(Long candidateId) {
    return resumeRepository.findByCandidateIdAndIsActiveTrue(candidateId).stream().map(this::buildFullResponse).toList();
  }

  @Override
  public ResumeResponse updatePersonalInfo(Long resumeId, Long candidateId, PersonalInfoResponse request) throws Exception {
    Resume resume = getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);

    PersonalInfo personalInfo = resume.getPersonalInfo();
    if(personalInfo == null) {
      personalInfo = new PersonalInfo();
    }

    if(request.getFirstName() != null) personalInfo.setFirstName(request.getFirstName());
    if(request.getLastName() != null) personalInfo.setLastName(request.getLastName());
    if(request.getEmail() != null) personalInfo.setEmail(request.getEmail());
    if(request.getPhone() != null) personalInfo.setPhone(request.getPhone());
    if(request.getCity() != null) personalInfo.setCity(request.getCity());
    if(request.getCountry() != null) personalInfo.setCountry(request.getCountry());
    if(request.getLinkedinUrl() != null) personalInfo.setLinkedinUrl(request.getLinkedinUrl());
    if(request.getWebsiteUrl() != null) personalInfo.setWebsiteUrl(request.getWebsiteUrl());
    if(request.getPortfolioUrl() != null) personalInfo.setPortfolioUrl(request.getPortfolioUrl());
    if(request.getGithubUrl() != null) personalInfo.setGithubUrl(request.getGithubUrl());
    if(request.getHeadLine() != null) personalInfo.setHeadLine(request.getHeadLine());

    resume.setPersonalInfo(personalInfo);
    return buildFullResponse(resumeRepository.save(resume));
  }

  @Override
  public ResumeResponse updateSummary(Long resumeId, Long candidateId, String summary) throws Exception {

    Resume resume = getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);
    resume.setSummary(summary);
    return buildFullResponse(resumeRepository.save(resume));
  }

  @Override
  public ResumeResponse setDefaultResume(Long resumeId, Long candidateId) throws Exception {
    Resume resume = getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);

    resumeRepository.findByCandidateIdAndIsDefaultTrue(candidateId).ifPresent(existing -> {
      existing.setIsDefault(false);
      resumeRepository.save(existing);
    });

    resume.setIsDefault(true);
    return buildFullResponse(resumeRepository.save(resume));
  }

  @Override
  public void deleteResume(Long resumeId, Long candidateId) throws Exception {
    Resume resume = getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);
    resume.setIsActive(false);
    resume.setIsDefault(false);
    buildFullResponse(resumeRepository.save(resume));
  }

  @Override
  public Resume getResumeEntityById(Long resumeId) throws Exception {
    return resumeRepository.findById(resumeId).orElseThrow(() -> new Exception("Resume not found!"));
  }

  private ResumeResponse buildFullResponse(Resume resume) {
    List<WorkExperienceResponse> workExperienceResponses = workExperienceRepository.findByResume_IdOrderByDisplayOrderAsc(resume.getId())
      .stream().map(WorkExperienceMapper::toWorkExperienceResponse).toList();

    List<EducationResponse> educationResponses = educationRepository.findByResume_IdOrderByDisplayOrderAsc(resume.getId())
      .stream().map(ResumeMapper::toEducationResponse).toList();

    List<ProjectResponse> projectResponses = projectRepository.findByResume_IdOrderByDisplayOrderAsc(resume.getId())
      .stream().map(ResumeMapper::toProjectResponse).toList();

    List<LanguageResponse> languageResponses = languageRepository.findByResume_IdOrderByDisplayOrderAsc(resume.getId())
      .stream().map(ResumeMapper::toLanguageResponse).toList();

    List<ResumeSkillResponse> resumeSkillResponses = resumeSkillRepository.findByResume_IdOrderByDisplayOrderAsc(resume.getId())
      .stream().map(ResumeMapper::toSkillResponse).toList();

    return ResumeMapper.toResponse(resume, workExperienceResponses, educationResponses, resumeSkillResponses, projectResponses, languageResponses);
  }

  private void assertOwner(Resume resume, Long candidateId) throws Exception {
    if(!resume.getCandidateId().equals(candidateId)) {
      throw new Exception("No resume found with id");
    }
  }

}
