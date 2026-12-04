package com.ritik.job.payload;

import com.ritik.job.domain.AIShortListStatus;
import com.ritik.job.domain.ApplicationStatus;
import lombok.Data;

@Data
public class CompanyApplicationFilterRequest {

  private Long jobId;

  private ApplicationStatus status;

  private Boolean isStarred;

  private Integer minAiScore;

  private AIShortListStatus aiShortListStatus;

  private String sortBy;
}
