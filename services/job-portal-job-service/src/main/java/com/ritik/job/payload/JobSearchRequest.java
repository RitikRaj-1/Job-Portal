package com.ritik.job.payload;

import com.ritik.job.domain.ExperienceLevel;
import com.ritik.job.domain.JobStatus;
import com.ritik.job.domain.JobType;
import com.ritik.job.domain.WorkMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSearchRequest {

  private String keyword;

  private Long categoryId;

  private List<Long> skillIds;

  private List<Long> tagIds;

  private Long companyId;

  /** Matches city, state, or country (case-insensitive LIKE). */
  private String location;

  /** Salary overlap - job's max salary must be >= minSalary. */
  private BigDecimal minSalary;

  /** Salary overlap - job's min salary must be <= maxSalary. */
  private BigDecimal maxSalary;

  private JobType jobType;

  private WorkMode workMode;

  private ExperienceLevel experienceLevel;

  /** Defaults to OPEN in the service when null. */
  private JobStatus status;

  private Integer minOpenings;

  private Integer maxOpenings;
}
