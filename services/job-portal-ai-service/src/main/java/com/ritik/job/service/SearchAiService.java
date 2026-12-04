package com.ritik.job.service;

import com.ritik.job.client.GeminiClient;
import com.ritik.job.dto.response.JobAlertSuggestResponse;
import com.ritik.job.dto.response.SearchEnhanceResponse;
import com.ritik.job.payload.JobAlertSggestRequest;
import com.ritik.job.payload.SearchEnhanceRequest;
import org.springframework.stereotype.Service;

@Service
public class SearchAiService {

  private final GeminiClient geminiClient;

  public SearchAiService(GeminiClient geminiClient) {
    this.geminiClient = geminiClient;
  }

  private final String SYSTEM_PROMPT = """
        You are a job search expert and career advisor with deep knowledge of the Indian job market.
        You extract structured search criteria from natural language and provide data-driven career recommendations.
        Always use the exact enum values specified in the prompt — never invent new values.
        When asked for JSON, respond ONLY with valid JSON — no explanation, no markdown fences.
        """;

  private final String SEARCH_PROMPT = """
        Extract structured job search criteria from this natural language query.

        User Query: "%s"

        Analyze the query and extract ALL implied and explicit search criteria.

        Valid jobTypes: FULL_TIME, PART_TIME, CONTRACT, INTERNSHIP, FREELANCE
        Valid workModes: REMOTE, HYBRID, ON_SITE
        Valid experienceLevels: ENTRY, MID, SENIOR, LEAD, EXECUTIVE

        {
          "keywords": ["keyword1", "keyword2"],
          "locations": ["city1", "city2"],
          "jobTypes": ["FULL_TIME"],
          "workModes": ["REMOTE"],
          "experienceLevels": ["ENTRY"],
          "minSalary": null,
          "skills": ["skill1", "skill2"]
        }

        Rules:
        - Only include fields that are mentioned or clearly implied
        - Use null for minSalary if not mentioned
        - Use empty arrays [] for fields not mentioned
        - "freshers" or "entry level" -> ENTRY experience level
        - "senior" or "5+ years" -> SENIOR experience level
        - "wfh" or "work from home" -> REMOTE work mode
        """;

  private final String JOB_ALERT_PROMPT = """
        Based on this candidate's profile, suggest optimal job alert criteria to find the best matching jobs.

        Candidate Profile:
        - Skills: %s
        - Experience Level: %s
        - Previous Job Titles: %s
        - Education: %s

        Valid jobTypes: FULL_TIME, PART_TIME, CONTRACT, INTERNSHIP, FREELANCE
        Valid workModes: REMOTE, HYBRID, ON_SITE
        Valid experienceLevels: ENTRY, MID, SENIOR, LEAD, EXECUTIVE

        {
          "suggestedKeywords": ["keyword1", "keyword2"],
          "suggestedLocations": ["city1", "city2"],
          "suggestedJobTypes": ["FULL_TIME"],
          "suggestedWorkModes": ["REMOTE", "HYBRID"],
          "suggestedExperienceLevels": ["MID"],
          "suggestedIndustries": ["Technology", "Finance"],
          "reasoning": "Brief explanation of why these criteria were chosen"
        }
        """;

  public SearchEnhanceResponse enhanceSearch(SearchEnhanceRequest request) throws Exception {
    String formatted_prompt = SEARCH_PROMPT.formatted(request.getQuery());
    return geminiClient.generateJSON(SYSTEM_PROMPT, formatted_prompt, SearchEnhanceResponse.class);
  }

  public JobAlertSuggestResponse suggestJobAlertCriteria(JobAlertSggestRequest request) throws Exception {
    String skills = request.getSkills() != null ? String.join(", ", request.getSkills()) : "Not provided";
    String jobTitles = request.getPreviousJobTitles() != null ? String.join(", ", request.getPreviousJobTitles()) : "Not provided";
    String education = request.getEducations() != null ? String.join(", ", request.getEducations()) : "Not provided";

    String formatted_prompt = JOB_ALERT_PROMPT.formatted(
      skills,
      request.getExperienceLevel(),
      jobTitles,
      education
    );

    return geminiClient.generateJSON(SYSTEM_PROMPT, formatted_prompt, JobAlertSuggestResponse.class);
  }
}
