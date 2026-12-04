package com.ritik.job.mapper;

import com.ritik.job.dto.response.JobTagResponse;
import com.ritik.job.modal.JobTag;

public class JobTagMapper {

  public static JobTagResponse toTagResponse(JobTag jobTag) {

    return JobTagResponse.builder()
      .id(jobTag.getId())
      .name(jobTag.getName())
      .slug(jobTag.getSlug())
      .build();
  }
}
