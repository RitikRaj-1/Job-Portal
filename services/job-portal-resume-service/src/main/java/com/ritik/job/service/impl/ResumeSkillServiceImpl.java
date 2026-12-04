package com.ritik.job.service.impl;

import com.ritik.job.dto.response.ResumeSkillResponse;
import com.ritik.job.mapper.ResumeMapper;
import com.ritik.job.modal.Resume;
import com.ritik.job.modal.ResumeSkill;
import com.ritik.job.payload.AddResumeSkillRequest;
import com.ritik.job.repository.ResumeSkillRepository;
import com.ritik.job.service.ResumeService;
import com.ritik.job.service.ResumeSkillService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResumeSkillServiceImpl implements ResumeSkillService{

  private final ResumeSkillRepository resumeSkillRepository;

  private final ResumeService resumeService;

  public ResumeSkillServiceImpl(ResumeSkillRepository resumeSkillRepository, ResumeService resumeService) {
    this.resumeSkillRepository = resumeSkillRepository;
    this.resumeService = resumeService;
  }

  @Override
  public ResumeSkillResponse addSkill(Long resumeId, Long candidateId, AddResumeSkillRequest request) throws Exception {
    Resume resume = resumeService.getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);

    ResumeSkill skill = ResumeSkill.builder()
      .displayOrder(request.getDisplayOrder())
      .proficiencyLevel(request.getProficiencyLevel())
      .resume(resume)
      .yearsOfExperience(request.getYearsOfExperience())
      .skillName(request.getSkillName())
      .build();

    ResumeSkill saved = resumeSkillRepository.save(skill);
    return ResumeMapper.toSkillResponse(saved);
  }

  @Override
  public List<ResumeSkillResponse> getSkills(Long resumeId) {
    return resumeSkillRepository.findByResume_IdOrderByDisplayOrderAsc(resumeId).stream().map(ResumeMapper::toSkillResponse).toList();
  }

  @Override
  public ResumeSkillResponse updateSkill(Long skillId, Long resumeId, Long candidateId, AddResumeSkillRequest request) throws Exception {
    ResumeSkill skill = getSkillEntity(skillId);
    assertOwner(skill.getResume(), candidateId);

    skill.setSkillName(request.getSkillName());
    skill.setProficiencyLevel(request.getProficiencyLevel());
    skill.setYearsOfExperience(request.getYearsOfExperience());
    if(request.getDisplayOrder() != null) skill.setDisplayOrder(request.getDisplayOrder());

    return ResumeMapper.toSkillResponse(resumeSkillRepository.save(skill));
  }

  @Override
  public void deleteSkill(Long skillId, Long resumeId, Long candidateId) throws Exception {
    ResumeSkill skill = getSkillEntity(skillId);
    assertOwner(skill.getResume(), candidateId);
    resumeSkillRepository.delete(skill);
  }

  private ResumeSkill getSkillEntity(Long skillId) throws Exception {
    return resumeSkillRepository.findById(skillId).orElseThrow(() -> new Exception("No such skill found!"));
  }

  private void assertOwner(Resume resume, Long candidateId) throws Exception {
    if(!resume.getCandidateId().equals(candidateId)) {
      throw new Exception("No resume found with id");
    }
  }
}
