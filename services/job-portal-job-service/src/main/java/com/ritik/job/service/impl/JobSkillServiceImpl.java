package com.ritik.job.service.impl;

import com.ritik.job.dto.response.JobSkillResponse;
import com.ritik.job.mapper.JobSkillMapper;
import com.ritik.job.modal.JobSkill;
import com.ritik.job.payload.JobSkillRequest;
import com.ritik.job.repository.JobSkillRepository;
import com.ritik.job.service.JobSkillService;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JobSkillServiceImpl implements JobSkillService {

  private final JobSkillRepository jobSkillRepository;

  public JobSkillServiceImpl(JobSkillRepository jobSkillRepository) {
    this.jobSkillRepository = jobSkillRepository;
  }

  @Override
  public JobSkillResponse createSkill(JobSkillRequest request) throws Exception {
    if(jobSkillRepository.existsByName(request.getName())) {
      throw new Exception("skill name already exist");
    }
    String slug = generateUniqueSlug(request.getName());
    JobSkill jobSkill = JobSkill.builder()
      .name(request.getName())
      .slug(slug)
      .category(request.getCategory())
      .active(true)
      .build();

    JobSkill saved = jobSkillRepository.save(jobSkill);
    return JobSkillMapper.toJobSkillResponse(saved);
  }

  @Override
  public List<JobSkillResponse> getAllSkills() {
    return jobSkillRepository.findByActiveTrue().stream().map(JobSkillMapper::toJobSkillResponse).toList();
  }

  @Override
  public JobSkillResponse getSkillById(Long id) throws Exception {
    JobSkill jobSkill = jobSkillRepository.findById(id).orElseThrow(() -> new Exception("Job skill not found."));
    return JobSkillMapper.toJobSkillResponse(jobSkill);
  }

  @Override
  public JobSkillResponse updateSkill(Long id, JobSkillRequest request) throws Exception {
    JobSkill jobSkill = jobSkillRepository.findById(id).orElseThrow(() -> new Exception("Job skill not found."));
    if(!jobSkill.getName().equals(request.getName()) && jobSkillRepository.existsByName(request.getName())) {
      throw new Exception("Skill name already exists");
    }
    jobSkill.setCategory(request.getCategory());
    jobSkill.setName(request.getName());

    JobSkill updated = jobSkillRepository.save(jobSkill);
    return JobSkillMapper.toJobSkillResponse(updated);
  }

  @Override
  public void deleteSkill(Long id) throws Exception {
    JobSkill jobSkill = jobSkillRepository.findById(id).orElseThrow(() -> new Exception("Job skill not found."));
    jobSkill.setActive(false);
    jobSkillRepository.save(jobSkill);
  }

  @Override
  public Set<JobSkill> getSkillsByIds(Set<Long> ids) {
    return new HashSet<>(jobSkillRepository.findAllById(ids));
  }

  private String generateUniqueSlug(String name) {
    String base = name.toLowerCase()
      .replaceAll("[^a-z0-9\\s+]", "").trim().replaceAll("[\\s+]+","-");

    if(!jobSkillRepository.existsBySlug(base)) {
      return base;
    }

    int count=1;
    while(jobSkillRepository.existsBySlug(base + "-" + count)) {
      count++;
    }
    return base + "-" + count;
  }
}
