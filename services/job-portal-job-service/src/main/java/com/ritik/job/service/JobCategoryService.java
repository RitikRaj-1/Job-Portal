package com.ritik.job.service;


import com.ritik.job.dto.response.JobCategoryResponse;
import com.ritik.job.modal.JobCategory;
import com.ritik.job.payload.JobCategoryRequest;

import java.util.List;

public interface JobCategoryService {

  JobCategoryResponse createJobCategory(JobCategoryRequest req) throws Exception;

  List<JobCategoryResponse> getAllJobCategories();

  JobCategoryResponse getJobCategoryById(Long id) throws Exception;

  JobCategoryResponse updateJobCategory(Long id, JobCategoryRequest req) throws Exception;

  void deleteJobCategory(Long id) throws Exception;

  JobCategory getJobCategoryEntityById(Long id) throws Exception;
}
