package com.ritik.job.mapper;

import com.ritik.job.dto.response.EducationResponse;
import com.ritik.job.dto.response.LanguageResponse;
import com.ritik.job.dto.response.PersonalInfoResponse;
import com.ritik.job.dto.response.ProjectResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.dto.response.ResumeSkillResponse;
import com.ritik.job.dto.response.WorkExperienceResponse;
import com.ritik.job.modal.Education;
import com.ritik.job.modal.Language;
import com.ritik.job.modal.PersonalInfo;
import com.ritik.job.modal.Project;
import com.ritik.job.modal.Resume;
import com.ritik.job.modal.ResumeSkill;

import java.util.List;

public class ResumeMapper {

  public static PersonalInfoResponse toPersonalInfoResponse(PersonalInfo personalInfo) {

    if(personalInfo == null) return null;

    return PersonalInfoResponse.builder()
      .firstName(personalInfo.getFirstName())
      .lastName(personalInfo.getLastName())
      .email(personalInfo.getEmail())
      .phone(personalInfo.getPhone())
      .headLine(personalInfo.getHeadLine())
      .country(personalInfo.getCountry())
      .city(personalInfo.getCity())
      .githubUrl(personalInfo.getGithubUrl())
      .linkedinUrl(personalInfo.getLinkedinUrl())
      .portfolioUrl(personalInfo.getPortfolioUrl())
      .websiteUrl(personalInfo.getWebsiteUrl())
      .build();
  }

  public static ResumeResponse toResponse(Resume resume,
                                          List<WorkExperienceResponse> workExperiences,
                                          List<EducationResponse> educations,
                                          List<ResumeSkillResponse> skills,
                                          List<ProjectResponse> projects,
                                          List<LanguageResponse> languages) {
    if(resume == null) return null;

    return ResumeResponse.builder()
      .id(resume.getId())
      .candidateId(resume.getCandidateId())
      .title(resume.getTitle())
      .template(resume.getTemplate())
      .visibility(resume.getVisibility())
      .isDefault(resume.getIsDefault())
      .personalInfoResponse(toPersonalInfoResponse(resume.getPersonalInfo()))
      .summary(resume.getSummary())
      .completionScore(resume.getCompletionScore())
      .createdAt(resume.getCreatedAt())
      .updatedAt(resume.getUpdatedAt())
      .workExperiences(workExperiences)
      .skills(skills)
      .educations(educations)
      .languages(languages)
      .projects(projects)
      .build();
  }

  public static ResumeSkillResponse toSkillResponse(ResumeSkill skill) {

    if (skill == null) return null;

    return ResumeSkillResponse.builder()
      .id(skill.getId())
      .skillName(skill.getSkillName())
      .proficiencyLevel(skill.getProficiencyLevel())
      .yearsOfExperience(skill.getYearsOfExperience())
      .displayOrder(skill.getDisplayOrder())
      .build();
  }

  public static EducationResponse toEducationResponse(Education edu) {

    if (edu == null) return null;

    return EducationResponse.builder()
      .id(edu.getId())
      .institutionName(edu.getInstitutionName())
      .degree(edu.getDegree())
      .fieldOfStudy(edu.getFieldOfStudy())
      .grade(edu.getGrade())
      .startDate(edu.getStartDate())
      .endDate(edu.getEndDate())
      .isCurrentlyStudying(edu.getIsCurrentlyStudying())
      .description(edu.getDescription())
      .displayOrder(edu.getDisplayOrder())
      .build();
  }

  public static ProjectResponse toProjectResponse(Project project) {

    if (project == null) return null;

    return ProjectResponse.builder()
      .id(project.getId())
      .title(project.getTitle())
      .description(project.getDescription())
      .technologies(project.getTechnologies())
      .projectUrl(project.getProjectUrl())
      .sourceCodeUrl(project.getSourceCodeUrl())
      .startDate(project.getStartDate())
      .endDate(project.getEndDate())
      .isOngoing(project.getIsOngoing())
      .displayOrder(project.getDisplayOrder())
      .build();
  }

  public static LanguageResponse toLanguageResponse(Language lang) {

    if (lang == null) return null;

    return LanguageResponse.builder()
      .id(lang.getId())
      .languageName(lang.getLanguageName())
      .proficiency(lang.getProficiency())
      .displayOrder(lang.getDisplayOrder())
      .build();
  }
}
