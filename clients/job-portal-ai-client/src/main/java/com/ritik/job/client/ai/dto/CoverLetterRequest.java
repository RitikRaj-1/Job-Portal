package com.ritik.job.client.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CoverLetterRequest {

  private String jobTitle;
  private String jobDescription;
  private String candidateName;
  private String candidateSummary;
  private List<String> candidateSkills;
  private List<String> candidateExperience;
  private String targetCompanyName;
}
