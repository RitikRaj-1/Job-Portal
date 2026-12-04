package com.ritik.job.service;

import com.ritik.job.client.GeminiClient;
import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.SalaryRangeResponse;
import com.ritik.job.payload.JobDescriptionRequest;
import com.ritik.job.payload.SalaryRangeRequest;
import org.springframework.stereotype.Service;

@Service
public class JobAiService {

  private final GeminiClient geminiClient;

  public JobAiService(GeminiClient geminiClient) {
    this.geminiClient = geminiClient;
  }

  private final String SYSTEM_PROMPT = """
        You are a senior HR professional and technical recruiter with deep knowledge of the Indian job market (2025-2026).
        You specialize in writing job descriptions, compensation benchmarking, and talent acquisition.
        Always write in a professional, engaging, inclusive, and bias-free tone.
        When asked for JSON, respond ONLY with valid JSON — no explanation, no markdown fences.
        """;

  private final String JOB_DESCRIPTION_PROMPT = """
        Write a comprehensive, engaging, and inclusive job description.

        Job Details:
        - Title: %s
        - Required Skills: %s
        - Experience Level: %s
        - Job Type: %s
        - Work Mode: %s
        - Category: %s
        - Additional Context: %s

        Format the response in clean markdown with EXACTLY these sections:

        ## About the Role
        [2-3 compelling sentences describing the role and its impact]

        ## Key Responsibilities
        - [6 specific, action-oriented bullet points]

        ## Requirements
        - [5-6 essential qualifications and skills]

        ## Nice to Have
        - [3-4 bonus qualifications]

        ## What We Offer
        - [4-5 benefits and perks]

        Do NOT include placeholder company names.
        """;

  private final String JOB_REQUIREMENT_PROMPT = """
        Generate professional job requirements and responsibilities for this role.

        Job Title: %s
        Category: %s

        Format in markdown:

        ## Responsibilities
        - [5 specific bullet points]

        ## Requirements
        - [5 specific bullet points]

        Keep it concise and ATS-friendly.
        """;

  private final String SALARY_RANGE_PROMPT = """
        Provide a realistic and competitive salary range for this role.

        Role Details:
        - Job Title: %s
        - Required Skills: %s
        - Experience Level: %s
        - Job Type: %s
        - Location: %s

        {
          "minSalary": 600000,
          "maxSalary": 1200000,
          "currency": "INR",
          "period": "YEARLY",
          "marketInsight": "Brief 1-2 sentence insight about this role's compensation trend in the current Indian market"
        }

        minSalary and maxSalary must be numbers (not strings). Use realistic current Indian market rates.
        """;

  private final String JOB_RESPONSIBILITIES_PROMPT = """
        Generate 6 specific, action-oriented job responsibilities for this role.

        Job Title: %s
        Category: %s

        Return ONLY a plain bullet list (no headings, no markdown headers):
        - [responsibility 1]
        - [responsibility 2]

        Keep each bullet concise (under 15 words), start with a strong action verb.
        """;

  private final String JOB_BENEFITS_PROMPT = """
        Generate 6 competitive, attractive job benefits for this role.

        Job Title: %s
        Category: %s
        Job Type: %s

        Return ONLY a plain bullet list (no headings, no markdown headers):
        - [benefit 1]
        - [benefit 2]
        ...

        Include a mix of: compensation perks, health/wellness, growth, flexibility, and culture benefits.
        Keep each bullet concise and specific.
        """;

  private final String JOB_SKILLS_PROMPT = """
        Recommend the most relevant skills for this job posting.

        Job Title: %s
        Description: %s

        List 8-10 specific, relevant skills that candidates should have.
        Return a comma-separated list of skill names only.

        Example: Java, Spring Boot, PostgreSQL, Docker, REST APIs, Microservices
        """;

  private final String RECOMMEND_TAGS_PROMPT = """
        Recommend 8-10 relevant tags/keywords for this job posting that improve discoverability.

        Job Title: %s
        Description: %s

        Return ONLY a comma-separated list of short tag names (1-3 words each).
        Example: React, Frontend, JavaScript, Remote, Startup, Full Stack, Web Development
        """;

  public AiTextResponse generateJobDescription(JobDescriptionRequest request) throws Exception {

    String skills = request.getSkills() != null ? String.join(", ", request.getSkills()) : "Not Specified";
    String formatted_jobDesc = JOB_DESCRIPTION_PROMPT.formatted(
      request.getTitle(),
      skills,
      request.getExperienceLevel() != null ? request.getExperienceLevel() : "Not specified",
      request.getJobType() != null ? request.getJobType() : "Not specified",
      request.getWorkMode() != null ? request.getWorkMode() : "Not specified",
      request.getCategory() != null ? request.getCategory() : "Not specified",
      request.getAdditionalContext() != null ? request.getAdditionalContext() : "none"
    );

    return AiTextResponse.builder()
      .content(geminiClient.generateText(SYSTEM_PROMPT, formatted_jobDesc))
      .build();
  }

  public AiTextResponse generateJobRequirements(String title, String category) throws Exception {
    String formatted_prompt = JOB_REQUIREMENT_PROMPT.formatted(title, category);
    return AiTextResponse.builder()
      .content(geminiClient.generateText(SYSTEM_PROMPT, formatted_prompt))
      .build();
  }

  public SalaryRangeResponse suggestSalaryRange(SalaryRangeRequest request) throws Exception {
    String skills = request.getSkills() != null ? String.join(", ", request.getSkills()) : "Not Specified";
    String formatted_prompt = SALARY_RANGE_PROMPT.formatted(
      request.getTitle(),
      skills,
      request.getExperienceLevel() != null ? request.getExperienceLevel() : "MID",
      request.getJobType() != null ? request.getJobType() : "FULL_TIME",
      request.getLocation() != null ? request.getLocation() : "India"
    );

    return geminiClient.generateJSON(SYSTEM_PROMPT, formatted_prompt, SalaryRangeResponse.class);
  }

  public AiTextResponse generateJobResponsibilities(String title, String category) throws Exception {
    String formatted_prompt = JOB_RESPONSIBILITIES_PROMPT.formatted(title, category);
    return AiTextResponse.builder()
      .content(geminiClient.generateText(SYSTEM_PROMPT, formatted_prompt))
      .build();
  }

  public AiTextResponse generateJobBenefits(String title, String category, String jobType) throws Exception {
    String formatted_prompt = JOB_BENEFITS_PROMPT.formatted(title, category, jobType);
    return AiTextResponse.builder()
      .content(geminiClient.generateText(SYSTEM_PROMPT, formatted_prompt))
      .build();
  }

  public AiTextResponse recommendSkillsForJob(String title, String description) throws Exception {
    String formatted_prompt = JOB_SKILLS_PROMPT.formatted(title, description);
    return AiTextResponse.builder()
      .content(geminiClient.generateText(SYSTEM_PROMPT, formatted_prompt))
      .build();
  }

  public AiTextResponse recommentTagsForJob(String title, String description) throws Exception {
    String formatted_prompt = RECOMMEND_TAGS_PROMPT.formatted(title, description);
    return AiTextResponse.builder()
      .content(geminiClient.generateText(SYSTEM_PROMPT, formatted_prompt))
      .build();
  }
}
