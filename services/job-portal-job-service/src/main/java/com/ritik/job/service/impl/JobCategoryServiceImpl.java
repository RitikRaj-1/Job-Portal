package com.ritik.job.service.impl;

import com.ritik.job.dto.response.JobCategoryResponse;
import com.ritik.job.mapper.JobCategoryMapper;
import com.ritik.job.modal.JobCategory;
import com.ritik.job.payload.JobCategoryRequest;
import com.ritik.job.repository.JobCategoryRepository;
import com.ritik.job.service.JobCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobCategoryServiceImpl implements JobCategoryService {

  private final JobCategoryRepository jobCategoryRepository;

  public JobCategoryServiceImpl(JobCategoryRepository jobCategoryRepository) {
    this.jobCategoryRepository = jobCategoryRepository;
  }

  @Override
  public JobCategoryResponse createJobCategory(JobCategoryRequest req) throws Exception {

    if(jobCategoryRepository.existsByName(req.getName())) {
      throw new RuntimeException("Job category with name already exists");
    }
    JobCategory parent = null;

    if(req.getParentId() != null) {
      parent = getJobCategoryEntityById(req.getParentId());
    }
    String slug = generateUniqueSlug(req.getName());
    JobCategory jobCategory = JobCategory.builder()
      .name(req.getName())
      .description(req.getDescription())
      .parent(parent)
      .slug(slug)
      .iconUrl(req.getIconUrl())
      .active(true)
      .build();

    JobCategory saved = jobCategoryRepository.save(jobCategory);
    return JobCategoryMapper.toJobCategoryResponse(saved, false);
  }

  @Override
  public List<JobCategoryResponse> getAllJobCategories() {
    return jobCategoryRepository.findByActiveTrue().stream()
      .map(jobCategory -> JobCategoryMapper.toJobCategoryResponse(jobCategory, false))
      .toList();
  }

  @Override
  public JobCategoryResponse getJobCategoryById(Long id) throws Exception {
    JobCategory jobCategory = getJobCategoryEntityById(id);
    return JobCategoryMapper.toJobCategoryResponse(jobCategory, true);
  }

  @Override
  public JobCategoryResponse updateJobCategory(Long id, JobCategoryRequest req) throws Exception {

    JobCategory category = getJobCategoryEntityById(id);

    if (!category.getName().equals(req.getName()) &&
      jobCategoryRepository.existsByName(req.getName())) {

      throw new Exception("Category name already exist, choose different name");
    }

    JobCategory parent = null;

    if (req.getParentId() != null) {
      if (req.getParentId().equals(id)) {
        throw new Exception("A category cannot be its own parent");
      }
      parent = getJobCategoryEntityById(req.getParentId());
    }

    category.setName(req.getName());
    category.setDescription(req.getDescription());
    category.setIconUrl(req.getIconUrl());
    category.setParent(parent);

    JobCategory updated = jobCategoryRepository.save(category);

    return JobCategoryMapper.toJobCategoryResponse(updated, true);
  }

  @Override
  public void deleteJobCategory(Long id) throws Exception {
    JobCategory category = getJobCategoryEntityById(id);
    category.setActive(false);
    category.setParent(null);
    jobCategoryRepository.save(category);

  }

  @Override
  public JobCategory getJobCategoryEntityById(Long id) throws Exception {
    return jobCategoryRepository.findById(id).orElseThrow(() -> new Exception("Job category not found"));
  }

  private String generateUniqueSlug(String name) {
    String base = name.toLowerCase()
      .replaceAll("[^a-z0-9\\s+]", "").trim().replaceAll("[\\s+]+","-");

    if(!jobCategoryRepository.existsBySlug(base)) {
      return base;
    }

    int count=1;
    while(jobCategoryRepository.existsBySlug(base + "-" + count)) {
      count++;
    }
    return base + "-" + count;
  }
}
