package com.ritik.job.service.impl;

import com.ritik.job.dto.response.JobTagResponse;
import com.ritik.job.mapper.JobTagMapper;
import com.ritik.job.modal.JobTag;
import com.ritik.job.payload.JobTagRequest;
import com.ritik.job.repository.JobTagRepository;
import com.ritik.job.service.JobTagService;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JobTagServiceImpl implements JobTagService {

  private final JobTagRepository jobTagRepository;

  public JobTagServiceImpl(JobTagRepository jobTagRepository) {
    this.jobTagRepository = jobTagRepository;
  }

  @Override
  public JobTagResponse createTag(JobTagRequest request) throws Exception {
    if(jobTagRepository.existsByName(request.getName())) {
      throw new Exception("Tag name already exists");
    }
    String slug = generateUniqueSlug(request.getName());
    JobTag jobTag = JobTag.builder()
      .name(request.getName())
      .slug(slug)
      .build();

    JobTag saved = jobTagRepository.save(jobTag);
    return JobTagMapper.toTagResponse(saved);
  }

  @Override
  public List<JobTagResponse> getAllTags() {
    return jobTagRepository.findAll().stream().map(JobTagMapper::toTagResponse).toList();
  }

  @Override
  public JobTagResponse getById(Long id) throws Exception {
    JobTag jobTag = jobTagRepository.findById(id).orElseThrow(() -> new Exception("No such job tag found"));
    return JobTagMapper.toTagResponse(jobTag);
  }

  @Override
  public JobTagResponse updateTag(Long id, JobTagRequest request) throws Exception {
    JobTag jobTag = jobTagRepository.findById(id).orElseThrow(() -> new Exception("No such job tag found"));
    if(jobTag.getName().equals(request.getName()) && jobTagRepository.existsByName(request.getName())) {
      throw new Exception("Tag name already exists");
    }
    jobTag.setName(request.getName());
    jobTagRepository.save(jobTag);
    return JobTagMapper.toTagResponse(jobTag);
  }

  @Override
  public void deleteTag(Long id) throws Exception {
  JobTag jobTag = getTagEntityById(id);
  jobTagRepository.delete(jobTag);
  }

  @Override
  public JobTag getTagEntityById(Long id) throws Exception {
    return jobTagRepository.findById(id).orElseThrow(() -> new Exception("No such job tag found"));
  }

  @Override
  public Set<JobTag> getTagsByIds(Set<Long> ids) {
    return new HashSet<>(jobTagRepository.findAllById(ids));
  }

  private String generateUniqueSlug(String name) {
    String base = name.toLowerCase()
      .replaceAll("[^a-z0-9\\s+]", "").trim().replaceAll("[\\s+]+","-");

    if(!jobTagRepository.existsBySlug(base)) {
      return base;
    }

    int count=1;
    while(jobTagRepository.existsBySlug(base + "-" + count)) {
      count++;
    }
    return base + "-" + count;
  }
}
