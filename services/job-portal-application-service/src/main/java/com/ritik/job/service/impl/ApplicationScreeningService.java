package com.ritik.job.service.impl;

import com.ritik.job.client.ai.AiApplicationClient;
import com.ritik.job.client.ai.dto.ScreeningScoreRequest;
import com.ritik.job.client.job.JobClient;
import com.ritik.job.client.resume.ResumeClient;
import com.ritik.job.domain.AIShortListStatus;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.dto.response.ScreeningScoreResponse;
import com.ritik.job.modal.Application;
import com.ritik.job.repository.ApplicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class ApplicationScreeningService {

  private static final Logger log = LoggerFactory.getLogger(ApplicationScreeningService.class);

  private final ApplicationRepository applicationRepository;

  private final JobClient jobClient;

  private final ResumeClient resumeClient;

  private final AiApplicationClient aiApplicationClient;

  public ApplicationScreeningService(ApplicationRepository applicationRepository,
                                     JobClient jobClient,
                                     ResumeClient resumeClient,
                                     AiApplicationClient aiApplicationClient) {
    this.applicationRepository = applicationRepository;
    this.jobClient = jobClient;
    this.resumeClient = resumeClient;
    this.aiApplicationClient = aiApplicationClient;
  }

  @Async("applicationTaskExecutor")
  public void screen(Long applicationId) {
    try {
      Application application = applicationRepository.findById(applicationId).orElse(null);
      if (application == null) {
        return;
      }
      JobResponse job = jobClient.getById(application.getJobId());
      ResumeResponse resume = resumeClient.getById(application.getResumeId(), application.getCandidateId());
      ScreeningScoreResponse score = aiApplicationClient.scoreCandidate(screeningRequest(job, resume));
      if (score == null) {
        return;
      }
      application.setAiScore(score.getScore());
      application.setAiShortListStatus(fromScore(score.getScore()));
      applicationRepository.save(application);
    } catch (RuntimeException exception) {
      log.warn("Background screening failed for application {}", applicationId, exception);
    }
  }

  static AIShortListStatus fromScore(int score) {
    if (score >= 80) {
      return AIShortListStatus.AUTO_SHORTLISTED;
    }
    if (score >= 60) {
      return AIShortListStatus.REVIEW_RECOMMENDED;
    }
    if (score >= 40) {
      return AIShortListStatus.PENDING_REVIEW;
    }
    return AIShortListStatus.LOW_MATCH;
  }

  private ScreeningScoreRequest screeningRequest(JobResponse job, ResumeResponse resume) {
    return ScreeningScoreRequest.builder()
      .jobTitle(job != null ? job.getTitle() : null)
      .experienceLevel(job != null && job.getExperienceLevel() != null ? job.getExperienceLevel().name() : null)
      .requiredSkills(ApplicationAiRequests.requiredSkills(job))
      .responsibilities(job != null ? job.getResponsibilities() : null)
      .candidateSummary(resume != null ? resume.getSummary() : null)
      .candidateSkills(ApplicationAiRequests.candidateSkills(resume))
      .candidateExperience(ApplicationAiRequests.candidateExperience(resume))
      .build();
  }
}
