package com.ritik.job.mapper;

import com.ritik.job.dto.response.JobSkillResponse;
import com.ritik.job.modal.JobSkill;

public class JobSkillMapper {

  public static JobSkillResponse toJobSkillResponse(JobSkill skill) {

    return JobSkillResponse.builder()
      .id(skill.getId())
      .name(skill.getName())
      .slug(skill.getSlug())
      .category(skill.getCategory())
      .active(skill.getActive())
      .build();
  }
}
