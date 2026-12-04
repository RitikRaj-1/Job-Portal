package com.ritik.job.service;

import com.ritik.job.client.GeminiClient;
import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.CareerFeedbackResponse;
import com.ritik.job.dto.response.ResumeImprovementResponse;
import com.ritik.job.dto.response.WorkExperienceBulletResponse;
import com.ritik.job.payload.CareerFeedbackRequest;
import com.ritik.job.payload.ResumeImprovementRequest;
import com.ritik.job.payload.ResumeSummaryRequest;
import com.ritik.job.payload.WorkExperienceBulletRequest;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class ResumeAIService {

  private final GeminiClient client;

  public ResumeAIService(GeminiClient client) {
    this.client = client;
  }

  private final String RESUME_PROMPT = """
        Write a compelling professional summary for a resume.

        Candidate Profile:
        - Target Job Title: %s
        - Years of Experience: %d
        - Work Experience: %s
        - Key Skills: %s
        - Education: %s

        Write a 3-4 sentence professional summary that:
        1. Opens with seniority level and area of expertise
        2. Highlights 2-3 key achievements or strengths with impact
        3. Mentions specific technical skills relevant to the target role
        4. Ends with a value proposition or career goal

        Rules:
        - Write in first person (no "I" at the start)
        - Be specific and results-oriented
        - Keep it under 80 words
        - Make it ATS-friendly
        """;

  private final String SYSTEM_PROMPT = """
        You are a senior resume writer and career coach with 15+ years of experience in the Indian tech job market.
        You specialize in ATS-optimized resumes, career coaching, and professional branding.
        Always be specific and results-oriented. Never use generic phrases like "hard-working", "team player", or "passionate".
        When asked for JSON, respond ONLY with valid JSON — no explanation, no markdown fences.
        """;

  private final String WORK_EXPERIENCE_PROMPT = """
        Transform this work experience into powerful, ATS-friendly resume bullet points.

        Role: %s at %s
        Raw Description: %s
        Achievements/Hints: %s

        Generate exactly 4-5 bullet points that:
        1. Start with strong action verbs (Developed, Led, Implemented, Architected, Optimized, Reduced, Increased, Delivered, Built, Designed)
        2. Include quantifiable metrics where possible (percentages, numbers, time saved)
        3. Highlight business impact and technical achievements
        4. Are concise (under 20 words each)
        5. Are ATS-friendly with relevant keywords

        {
          "bullets": ["bullet point 1", "bullet point 2", "bullet point 3", "bullet point 4", "bullet point 5"]
        }
        """;

  private final String CAREER_PROMPT = """
        Analyze this resume and deliver an honest, actionable career feedback report.

        Target Job Title (if provided): %s
        Resume Content:
        %s

        {
          "profileStrength": 65,
          "shortlistingIssues": [
            "Reason 1 why recruiters are skipping this profile",
            "Reason 2",
            "Reason 3"
          ],
          "improvements": [
            {
              "area": "Skills | Summary | Experience | Education | Projects | General",
              "issue": "What specifically is weak or missing",
              "action": "Concrete step the candidate should take to fix it",
              "priority": "HIGH | MEDIUM | LOW"
            }
          ],
          "targetJobs": [
            {
              "jobTitle": "Recommended Job Title",
              "reason": "Why this role suits the current profile",
              "skillMatch": "HIGH | MEDIUM | LOW"
            }
          ],
          "overallSummary": "2-3 sentences of honest, encouraging career advice"
        }

        Rules:
        - profileStrength: integer 0-100 reflecting overall job market readiness
        - shortlistingIssues: 3-5 candid reasons a recruiter would skip this resume
        - improvements: 4-6 items ordered by priority descending
        - targetJobs: 3-5 realistic job titles matching current skills and experience level
        - Be specific — mention actual skills, tools, or sections by name
        """;

  private final String RESUME_IMPROVEMENT_PROMPT = """
        Analyze this resume and provide specific, actionable improvement suggestions.

        Target Job Title: %s

        Resume Content:
        %s

        {
          "overallScore": 72,
          "improvements": [
            {
              "section": "Summary or Experience or Skills or Education or General",
              "issue": "What is wrong or missing",
              "suggestion": "Specific action to fix it",
              "priority": "High or Medium or Low"
            }
          ],
          "strengths": ["what is already good about this resume"],
          "summary": "2-sentence overall assessment"
        }

        Provide 4-6 specific improvements. Score should be 0-100.
        """;

  private final String software_developer = "Software developer";

  public AiTextResponse generateProfessionalSummary(ResumeSummaryRequest req) throws Exception {
    String experiences = req.getWorkExperiences() != null ?
      req.getWorkExperiences().stream().map(e -> e.getJobTitle() + " at "
        + e.getCompany() + (e.getDescription() != null && !e.getDescription().isBlank() ? ": " + e.getDescription() : "")).collect(Collectors.joining("; ")) : "Not provided";

    String skills = req.getSkills() != null
      ? String.join(", ", req.getSkills())
      : "Not provided";

    String educations = req.getEducations() != null
      ? req.getEducations().stream()
      .map(e -> e.getDegree()
        + (e.getFieldOfStudy() != null ? " in " + e.getFieldOfStudy() : "")
        + (e.getInstitutionName() != null ? " from " + e.getInstitutionName() : ""))
      .collect(Collectors.joining("; "))
      : "Not provided";

    String formatted_prompt = RESUME_PROMPT.formatted(req.getTargetJobTitle() != null ? req.getTargetJobTitle() : software_developer,
      req.getYearOfExperience() != null ? req.getYearOfExperience() : 0,
      experiences, skills, educations);

    return AiTextResponse.builder()
      .content(client.generateText(SYSTEM_PROMPT, formatted_prompt))
      .build();
  }

  public WorkExperienceBulletResponse generateWorkExperienceBullet(WorkExperienceBulletRequest request) throws Exception {

    String formatted_prompt = WORK_EXPERIENCE_PROMPT.formatted(request.getJobTitle(),
      request.getCompany() != null ? request.getCompany() : "the company",
      request.getRawDescription(), request.getAchievementsHint() != null ? request.getAchievementsHint() : "None");

    return client.generateJSON(SYSTEM_PROMPT, formatted_prompt, WorkExperienceBulletResponse.class);
  }

  public CareerFeedbackResponse getCareerFeedback(CareerFeedbackRequest request) throws Exception {
    String formatted_prompt = CAREER_PROMPT.formatted(request.getTargetJobTitle() != null ? request.getTargetJobTitle() : "Not specified",
      request.getResumeContent());

    return client.generateJSON(SYSTEM_PROMPT, formatted_prompt, CareerFeedbackResponse.class);
  }

  public ResumeImprovementResponse getResumeImprovementTips(ResumeImprovementRequest request) throws Exception {
    String formatted_prompt = RESUME_IMPROVEMENT_PROMPT.formatted(request.getTargetJobTitle() != null ? request.getTargetJobTitle() : "Not specified",
      request.getResumeContent());

    return client.generateJSON(SYSTEM_PROMPT, formatted_prompt, ResumeImprovementResponse.class);
  }
}
