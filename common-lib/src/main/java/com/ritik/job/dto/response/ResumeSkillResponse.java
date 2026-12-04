package com.ritik.job.dto.response;

import com.ritik.job.domain.ProficiencyLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResumeSkillResponse {

  private Long id;
  private String skillName;
  private ProficiencyLevel proficiencyLevel;
  private Integer yearsOfExperience;
  private Integer displayOrder;
}
