package com.ritik.job.mapper;

import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.JobSkillResponse;
import com.ritik.job.dto.response.JobTagResponse;
import com.ritik.job.modal.Job;
import com.ritik.job.modal.embeddable.JobLocation;
import com.ritik.job.modal.embeddable.SalaryRange;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

public class JobMapper {

  public static JobResponse toResponse(Job job, CompanyResponse companyResponse) {

    JobLocation loc = job.getLocation();
    SalaryRange sal = job.getSalaryRange();

    Set<JobSkillResponse> jobSkillResponses = job.getSkills() == null ? Collections.emptySet() :
      job.getSkills().stream().map(JobSkillMapper::toJobSkillResponse).collect(Collectors.toSet());

    Set<JobTagResponse> tags = job.getTags() == null ? Collections.emptySet() : job.getTags().stream().map(JobTagMapper::toTagResponse).collect(Collectors.toSet());

    return JobResponse.builder()
      .id(job.getId())
      .title(job.getTitle())
      .description(job.getDescription())
      .requirements(job.getRequirements())
      .responsibilities(job.getResponsibilities())
      .benefits(job.getBenefits())
      .company(companyResponse)
      .employerId(job.getEmployerId())
      .category(JobCategoryMapper.toJobCategoryResponse(job.getCategory(), false))
      .skills(jobSkillResponses)
      .tags(tags)

      // Location
      .address(loc != null ? loc.getAddress() : null)
      .city(loc != null ? loc.getCity() : null)
      .state(loc != null ? loc.getState() : null)
      .country(loc != null ? loc.getCountry() : null)
      .zipCode(loc != null ? loc.getZipCode() : null)

      // Salary
      .minSalary(sal != null ? sal.getMinSalary() : null)
      .maxSalary(sal != null ? sal.getMaxSalary() : null)

      // Classification
      .jobType(job.getJobType())
      .workMode(job.getWorkMode())
      .experienceLevel(job.getExperienceLevel())
      .jobStatus(job.getStatus())

      // Posting
      .openings(job.getOpenings())
      .applicationDeadLine(job.getApplicationDeadLine())
      .expiresAt(job.getExpiresAt())
      .active(job.getActive())

      // Timestamps
      .createdAt(job.getCreatedAt())
      .updatedAt(job.getUpdatedAt())
      .publishedAt(job.getPublishedAt())
      .closedAt(job.getClosedAt())
      .build();
  }
}
