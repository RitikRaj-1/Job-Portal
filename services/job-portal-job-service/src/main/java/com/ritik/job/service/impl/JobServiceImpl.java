package com.ritik.job.service.impl;

import com.ritik.job.client.company.CompanyClient;
import com.ritik.job.client.support.DownstreamServiceException;
import com.ritik.job.domain.JobStatus;
import com.ritik.job.dto.request.JobRequest;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.mapper.JobMapper;
import com.ritik.job.modal.Job;
import com.ritik.job.modal.JobCategory;
import com.ritik.job.modal.JobSkill;
import com.ritik.job.modal.JobTag;
import com.ritik.job.modal.embeddable.JobLocation;
import com.ritik.job.modal.embeddable.SalaryRange;
import com.ritik.job.payload.JobSearchRequest;
import com.ritik.job.repository.JobRepository;
import com.ritik.job.repository.JobSpecification;
import com.ritik.job.service.JobCategoryService;
import com.ritik.job.service.JobService;
import com.ritik.job.service.JobSkillService;
import com.ritik.job.service.JobTagService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class JobServiceImpl implements JobService {

  private static final Logger log = LoggerFactory.getLogger(JobServiceImpl.class);

  private final JobRepository jobRepository;

  private final JobCategoryService jobCategoryService;

  private final JobSkillService jobSkillService;

  private final JobTagService jobTagService;

  private final CompanyClient companyClient;

  public JobServiceImpl(JobRepository jobRepository, JobCategoryService jobCategoryService, JobSkillService jobSkillService, JobTagService jobTagService, CompanyClient companyClient) {
    this.jobRepository = jobRepository;
    this.jobCategoryService = jobCategoryService;
    this.jobSkillService = jobSkillService;
    this.jobTagService = jobTagService;
    this.companyClient = companyClient;
  }

  @Override
  public JobResponse createJob(Long employerId, JobRequest req) throws Exception {

    JobCategory jobCategory = jobCategoryService.getJobCategoryEntityById(req.getCategoryId());

    Set<JobSkill> jobSkills = req.getSkillIds() != null ? jobSkillService.getSkillsByIds(req.getSkillIds()) : Collections.emptySet();

    Set<JobTag> tags = req.getTagIds() != null ? jobTagService.getTagsByIds(req.getTagIds()) : Collections.emptySet();

    CompanyResponse employerCompany = requireEmployerCompany(employerId);
    Long companyId = employerCompany.getId();
    Job job = Job.builder()
      .employerId(employerId)
      .title(req.getTitle())
      .description(req.getDescription())
      .requirements(req.getRequirements())
      .responsibilities(req.getResponsibilities())
      .benefits(req.getBenefits())
      .companyId(companyId)
      .location(buildLocation(req))
      .salaryRange(buildSalaryRange(req))
      .jobType(req.getJobType())
      .workMode(req.getWorkMode())
      .experienceLevel(req.getExperienceLevel())
      .openings(req.getOpenings() != null ? req.getOpenings() : 1)
      .applicationDeadLine(req.getApplicationDeadline())
      .expiresAt(req.getExpiresAt())
      .category(jobCategory)
      .skills(jobSkills)
      .tags(tags)
      .active(true)
      .status(JobStatus.DRAFT)
      .build();

    Job saved = jobRepository.save(job);
    return convertToResponse(saved, new HashMap<>());
  }

  @Override
  public JobResponse getJobById(Long id) throws Exception {
    Job job = jobRepository.findById(id).orElseThrow(() -> new Exception("Job not found!"));
    return convertToResponse(job, new HashMap<>());
  }

  @Override
  public List<JobResponse> getJobs(JobSearchRequest jobSearchRequest) {
    List<Job> jobs = jobRepository.findAll(JobSpecification.build(jobSearchRequest));
    return toResponses(jobs);
  }

  @Override
  public List<JobResponse> getJobsByCompany(Long companyId) {
    List<Job> jobs = jobRepository.findByCompanyId(companyId);
    return toResponses(jobs);
  }

  @Override
  public JobResponse updateJob(Long jobId, Long employerId, JobRequest req) throws Exception {
    Job job = jobRepository.findById(jobId).orElseThrow(() -> new Exception("Job not found!"));
    assertEmployer(job, employerId);

    JobCategory jobCategory = jobCategoryService.getJobCategoryEntityById(req.getCategoryId());

    Set<JobSkill> jobSkills = req.getSkillIds() != null ? jobSkillService.getSkillsByIds(req.getSkillIds()) : Collections.emptySet();

    Set<JobTag> tags = req.getTagIds() != null ? jobTagService.getTagsByIds(req.getTagIds()) : Collections.emptySet();

    job.setTitle(req.getTitle());
    job.setDescription(req.getDescription());
    job.setRequirements(req.getRequirements());
    job.setResponsibilities(req.getResponsibilities());
    job.setBenefits(req.getBenefits());
    job.setCategory(jobCategory);
    job.setSkills(jobSkills);
    job.setTags(tags);
    job.setLocation(buildLocation(req));
    job.setSalaryRange(buildSalaryRange(req));
    job.setJobType(req.getJobType());
    job.setWorkMode(req.getWorkMode());
    job.setExperienceLevel(req.getExperienceLevel());
    job.setOpenings(req.getOpenings() != null ? req.getOpenings() : job.getOpenings());
    job.setApplicationDeadLine(req.getApplicationDeadline());
    job.setExpiresAt(req.getExpiresAt());

    Job saved = jobRepository.save(job);
    return convertToResponse(saved, new HashMap<>());
  }

  @Override
  public JobResponse publishJob(Long jobId, Long employerId) throws Exception {
    Job job = jobRepository.findById(jobId).orElseThrow(() -> new Exception("Job not found!"));
    assertEmployer(job, employerId);
    if(job.getStatus() == JobStatus.CLOSED || job.getStatus() == JobStatus.EXPIRED) {
      throw new Exception("Job is already closed or expired. Cannot publish.");
    }
    job.setStatus(JobStatus.OPEN);
    job.setPublishedAt(LocalDateTime.now());
    job.setActive(true);
    Job saved = jobRepository.save(job);
    return convertToResponse(saved, new HashMap<>());
  }

  @Override
  public JobResponse closeJob(Long jobId, Long employerId) throws Exception {
    Job job = jobRepository.findById(jobId).orElseThrow(() -> new Exception("Job not found!"));
    assertEmployer(job, employerId);
    if(job.getStatus() == JobStatus.CLOSED || job.getStatus() == JobStatus.EXPIRED) {
      throw new Exception("Job is already closed or expired. Cannot publish.");
    }
    job.setStatus(JobStatus.CLOSED);
    job.setClosedAt(LocalDateTime.now());
    job.setActive(false);
    Job saved = jobRepository.save(job);
    return convertToResponse(saved, new HashMap<>());
  }

  @Override
  public void deleteJob(Long jobId, Long employerId) throws Exception {
    Job job = jobRepository.findById(jobId).orElseThrow(() -> new Exception("Job not found!"));
    assertEmployer(job, employerId);
    jobRepository.delete(job);
  }

  @Override
  public List<JobResponse> getAllJobsAdmin() {
    return toResponses(jobRepository.findAll());
  }

  private SalaryRange buildSalaryRange(JobRequest req) {
    return SalaryRange.builder()
      .minSalary(req.getMinSalary())
      .maxSalary(req.getMaxSalary())
      .build();
  }

  private JobLocation buildLocation(JobRequest req) {
    return JobLocation.builder()
      .city(req.getCity())
      .state(req.getState())
      .country(req.getCountry())
      .zipCode(req.getZipCode())
      .address(req.getAddress())
      .build();
  }

  private List<JobResponse> toResponses(List<Job> jobs) {
    Map<Long, CompanyResponse> companies = new HashMap<>();
    return jobs.stream().map(job -> convertToResponse(job, companies)).toList();
  }

  private JobResponse convertToResponse(Job job, Map<Long, CompanyResponse> companies) {
    return JobMapper.toResponse(job, resolveCompany(job.getCompanyId(), companies));
  }

  private CompanyResponse requireEmployerCompany(Long employerId) throws Exception {
    try {
      CompanyResponse company = companyClient.getMine(employerId);
      if (company == null || company.getId() == null) {
        throw new Exception("Register a company before posting a job");
      }
      return company;
    } catch (DownstreamServiceException exception) {
      if (exception.indicatesNotFound()) {
        throw new Exception("Register a company before posting a job");
      }
      throw exception;
    }
  }

  private CompanyResponse resolveCompany(Long companyId, Map<Long, CompanyResponse> companies) {
    if (companyId == null) {
      return null;
    }
    return companies.computeIfAbsent(companyId, id -> {
      try {
        CompanyResponse company = companyClient.getById(id);
        if (company != null && company.getId() == null) {
          company.setId(id);
        }
        return company != null ? company : CompanyResponse.builder().id(id).build();
      } catch (RuntimeException exception) {
        log.warn("Company {} could not be loaded while building a job response: {}", id, exception.getMessage());
        return CompanyResponse.builder().id(id).build();
      }
    });
  }

  private void assertEmployer(Job job, Long employerId) throws Exception {
    if (!job.getEmployerId().equals(employerId)) {
      throw new Exception("You are not the employer who posted the job.!");
    }
  }
}
