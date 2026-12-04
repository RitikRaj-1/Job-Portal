package com.ritik.job.service.impl;

import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.JobSkillResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.dto.response.ResumeSkillResponse;
import com.ritik.job.dto.response.WorkExperienceResponse;

import java.util.List;
import java.util.Objects;

final class ApplicationAiRequests {

  private ApplicationAiRequests() {
  }

  static List<String> candidateSkills(ResumeResponse resume) {
    if (resume == null || resume.getSkills() == null) {
      return List.of();
    }
    return resume.getSkills().stream()
      .map(ResumeSkillResponse::getSkillName)
      .filter(Objects::nonNull)
      .toList();
  }

  static List<String> candidateExperience(ResumeResponse resume) {
    if (resume == null || resume.getWorkExperiences() == null) {
      return List.of();
    }
    return resume.getWorkExperiences().stream()
      .map(ApplicationAiRequests::describeExperience)
      .filter(text -> text != null && !text.isBlank())
      .toList();
  }

  static List<String> requiredSkills(JobResponse job) {
    if (job == null || job.getSkills() == null) {
      return List.of();
    }
    return job.getSkills().stream()
      .map(JobSkillResponse::getName)
      .filter(Objects::nonNull)
      .toList();
  }

  private static String describeExperience(WorkExperienceResponse experience) {
    if (experience == null) {
      return null;
    }
    if (experience.getDescription() == null || experience.getDescription().isBlank()) {
      return experience.getJobTitle();
    }
    if (experience.getJobTitle() == null || experience.getJobTitle().isBlank()) {
      return experience.getDescription();
    }
    return experience.getJobTitle() + ": " + experience.getDescription();
  }
}
