package com.ritik.job.service.impl;

import com.ritik.job.client.ai.AiApplicationClient;
import com.ritik.job.client.ai.dto.CoverLetterRequest;
import com.ritik.job.client.company.CompanyClient;
import com.ritik.job.client.job.JobClient;
import com.ritik.job.client.resume.ResumeClient;
import com.ritik.job.client.support.DownstreamServiceException;
import com.ritik.job.client.user.UserClient;
import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.domain.JobStatus;
import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.ApplicationResponse;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.event.ApplicationEventPublisher;
import com.ritik.job.mapper.ApplicationMapper;
import com.ritik.job.modal.Application;
import com.ritik.job.modal.ApplicationNote;
import com.ritik.job.payload.CompanyApplicationFilterRequest;
import com.ritik.job.payload.CreateApplicationRequest;
import com.ritik.job.payload.WithdrawApplicationRequest;
import com.ritik.job.repository.ApplicationNoteRepository;
import com.ritik.job.repository.ApplicationRepository;
import com.ritik.job.repository.ApplicationSpecification;
import com.ritik.job.service.ApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApplicationServiceImpl implements ApplicationService {

  private static final Logger log = LoggerFactory.getLogger(ApplicationServiceImpl.class);

  private final ApplicationRepository applicationRepository;

  private final ApplicationNoteRepository applicationNoteRepository;

  private final JobClient jobClient;

  private final ResumeClient resumeClient;

  private final UserClient userClient;

  private final CompanyClient companyClient;

  private final AiApplicationClient aiApplicationClient;

  private final ApplicationEventPublisher applicationEventPublisher;

  private final ApplicationScreeningService applicationScreeningService;

  public ApplicationServiceImpl(ApplicationRepository applicationRepository,
                                ApplicationNoteRepository applicationNoteRepository,
                                JobClient jobClient,
                                ResumeClient resumeClient,
                                UserClient userClient,
                                CompanyClient companyClient,
                                AiApplicationClient aiApplicationClient,
                                ApplicationEventPublisher applicationEventPublisher,
                                ApplicationScreeningService applicationScreeningService) {
    this.applicationRepository = applicationRepository;
    this.applicationNoteRepository = applicationNoteRepository;
    this.jobClient = jobClient;
    this.resumeClient = resumeClient;
    this.userClient = userClient;
    this.companyClient = companyClient;
    this.aiApplicationClient = aiApplicationClient;
    this.applicationEventPublisher = applicationEventPublisher;
    this.applicationScreeningService = applicationScreeningService;
  }

  @Override
  public ApplicationResponse createApplication(Long candidateId, CreateApplicationRequest request) throws Exception {
    if(applicationRepository.existsByCandidateIdAndJobId(candidateId, request.getJobId())) {
      throw new Exception("Already applied");
    }

    JobResponse job = requireOpenJob(request.getJobId());
    ResumeResponse resume = requireOwnedResume(request.getResumeId(), candidateId);
    UserResponse candidate = requireCandidate(candidateId);
    if(request.getCoverLetter() == null || request.getCoverLetter().isBlank()) {
      String generated = generateCoverLetter(candidate, resume, job);
      if(generated != null && !generated.isBlank()) {
        request.setCoverLetter(limit(generated, 3000));
      }
    }

    Application application = ApplicationMapper.toEntity(
      request,
      candidateId,
      job.getCompany().getId(),
      job.getEmployerId()
    );
    Application savedApplication = applicationRepository.save(application);
    applicationEventPublisher.publishSubmitted(savedApplication);
    applicationScreeningService.screen(savedApplication.getId());
    return buildFullResponse(savedApplication);
  }

  @Override
  public ApplicationResponse getApplicationById(Long id) throws Exception {
    return buildFullResponse(getApplicationEntity(id));
  }

  @Override
  public List<ApplicationResponse> getMyApplications(Long candidateId) {
    RemoteCache cache = new RemoteCache();
    return applicationRepository.findByCandidateId(candidateId).stream()
      .map(application -> buildFullResponse(application, cache))
      .toList();
  }

  @Override
  public List<ApplicationResponse> getApplicationsForCompany(Long userId, CompanyApplicationFilterRequest request) throws Exception {
    Long companyId = requireOwnedCompany(userId).getId();
    Sort sort = buildSort(request);
    RemoteCache cache = new RemoteCache();
    return applicationRepository.findAll(ApplicationSpecification.forCompanyWithFilters(
      companyId,
      request.getJobId(),
      request.getStatus(),
      request.getIsStarred(),
      request.getMinAiScore(),
      request.getAiShortListStatus()), sort)
      .stream()
      .map(application -> buildFullResponse(application, cache))
      .toList();
  }

  @Override
  public List<ApplicationResponse> getApplicationsForJob(Long jobId) {
    RemoteCache cache = new RemoteCache();
    return applicationRepository.findByJobId(jobId).stream()
      .map(application -> buildFullResponse(application, cache))
      .toList();
  }

  @Override
  public ApplicationResponse updateApplication(Long applicationId, Long employerId, ApplicationStatus status) throws Exception {
    if(status == null) {
      throw new Exception("Status cannot be null");
    }
    Application application = getApplicationEntity(applicationId);
    assertEmployer(application, employerId);
    if(application.getStatus() == ApplicationStatus.WITHDRAWN) {
      throw new Exception("Cannot update a withdrawn application");
    }

    ApplicationStatus previous = application.getStatus();
    application.setStatus(status);
    Application saved = applicationRepository.save(application);
    applicationEventPublisher.publishStatusChanged(saved, previous, status, null);
    return buildFullResponse(saved);
  }

  @Override
  public void deleteApplication(Long candidateId, Long applicationId, WithdrawApplicationRequest request) throws Exception {
    Application application = getApplicationEntity(applicationId);
    assertCandidate(application, candidateId);
    applicationRepository.delete(application);
  }

  @Override
  public ApplicationResponse withdraw(Long applicationId, Long candidateId, WithdrawApplicationRequest request) throws Exception {
    Application application = getApplicationEntity(applicationId);
    assertCandidate(application, candidateId);
    ApplicationStatus previous = application.getStatus();
    application.setStatus(ApplicationStatus.WITHDRAWN);
    if(request.getReason() != null) {
      application.setWithDrawnReason(request.getReason());
    }
    application.setWithDrawnAt(java.time.LocalDateTime.now());
    Application saved = applicationRepository.save(application);
    applicationEventPublisher.publishStatusChanged(saved, previous, ApplicationStatus.WITHDRAWN, request.getReason());
    return buildFullResponse(saved);
  }

  @Override
  public ApplicationResponse toggleStar(Long applicationId, Long employerId) throws Exception {
    Application application = getApplicationEntity(applicationId);
    assertEmployer(application, employerId);
    if(application.getIsStarred() == null) application.setIsStarred(true);
    else application.setIsStarred(!application.getIsStarred());
    Application saved = applicationRepository.save(application);
    return buildFullResponse(saved);
  }

  @Override
  public Application getApplicationEntity(Long id) throws Exception {
    return applicationRepository.findById(id).orElseThrow(() -> new Exception("Application not found"));
  }

  public ApplicationResponse buildFullResponse(Application application) {
    return buildFullResponse(application, new RemoteCache());
  }

  private ApplicationResponse buildFullResponse(Application application, RemoteCache cache) {
    JobResponse job = cache.job(application.getJobId(), () -> jobOrStub(application.getJobId()));
    CompanyResponse company = cache.company(application.getCompanyId(), () -> companyOrStub(application.getCompanyId()));
    UserResponse candidate = cache.user(application.getCandidateId(), () -> userOrStub(application.getCandidateId()));
    List<ApplicationNote> applicationNotes = applicationNoteRepository.findByApplicationId(application.getId());
    return ApplicationMapper.toResponse(application, job, company, candidate, applicationNotes);
  }

  private Sort buildSort(CompanyApplicationFilterRequest request) {
    if ("AI_SCORE_DESC".equals(request.getSortBy())) {
      return Sort.by(Sort.Order.desc("aiScore").with(Sort.NullHandling.NULLS_LAST));
    } else if ("AI_SCORE_ASC".equals(request.getSortBy())) {
      return Sort.by(Sort.Order.asc("aiScore").with(Sort.NullHandling.NULLS_LAST));
    }
    return Sort.by(Sort.Order.desc("appliedAt").with(Sort.NullHandling.NULLS_LAST));
  }

  private JobResponse requireOpenJob(Long jobId) throws Exception {
    JobResponse job;
    try {
      job = jobClient.getById(jobId);
    } catch (DownstreamServiceException exception) {
      if (exception.indicatesNotFound()) {
        throw new Exception("Job not found");
      }
      throw exception;
    }
    if (job == null) {
      throw new Exception("Job not found");
    }
    if (job.getJobStatus() != JobStatus.OPEN || !Boolean.TRUE.equals(job.getActive())) {
      throw new Exception("This job is not open for applications");
    }
    if (job.getApplicationDeadLine() != null && job.getApplicationDeadLine().isBefore(LocalDate.now())) {
      throw new Exception("The application deadline has passed");
    }
    if (job.getCompany() == null || job.getCompany().getId() == null || job.getEmployerId() == null) {
      throw new Exception("This job is missing its company or employer");
    }
    return job;
  }

  private ResumeResponse requireOwnedResume(Long resumeId, Long candidateId) throws Exception {
    try {
      ResumeResponse resume = resumeClient.getById(resumeId, candidateId);
      if (resume == null || !candidateId.equals(resume.getCandidateId())) {
        throw new Exception("Resume not found");
      }
      return resume;
    } catch (DownstreamServiceException exception) {
      if (exception.indicatesNotFound()) {
        throw new Exception("Resume not found");
      }
      throw exception;
    }
  }

  private UserResponse requireCandidate(Long candidateId) throws Exception {
    try {
      UserResponse user = userClient.getById(candidateId);
      if (user == null) {
        throw new Exception("Candidate not found");
      }
      return user;
    } catch (DownstreamServiceException exception) {
      if (exception.indicatesNotFound()) {
        throw new Exception("Candidate not found");
      }
      throw exception;
    }
  }

  private CompanyResponse requireOwnedCompany(Long userId) throws Exception {
    try {
      CompanyResponse company = companyClient.getMine(userId);
      if (company == null || company.getId() == null) {
        throw new Exception("No company is registered for this account");
      }
      return company;
    } catch (DownstreamServiceException exception) {
      if (exception.indicatesNotFound()) {
        throw new Exception("No company is registered for this account");
      }
      throw exception;
    }
  }

  private String generateCoverLetter(UserResponse candidate, ResumeResponse resume, JobResponse job) {
    try {
      CoverLetterRequest coverLetterRequest = CoverLetterRequest.builder()
        .jobTitle(job.getTitle())
        .jobDescription(job.getDescription())
        .candidateName(candidate.getFullName())
        .candidateSummary(resume.getSummary())
        .candidateSkills(ApplicationAiRequests.candidateSkills(resume))
        .candidateExperience(ApplicationAiRequests.candidateExperience(resume))
        .targetCompanyName(job.getCompany() != null ? job.getCompany().getName() : null)
        .build();
      AiTextResponse generated = aiApplicationClient.generateCoverLetter(coverLetterRequest);
      return generated != null ? generated.getContent() : null;
    } catch (RuntimeException exception) {
      log.warn("Cover letter generation failed for job {}. The application will be saved without one.", job.getId(), exception);
      return null;
    }
  }

  private JobResponse jobOrStub(Long jobId) {
    if (jobId == null) {
      return null;
    }
    try {
      JobResponse job = jobClient.getById(jobId);
      return job != null ? job : JobResponse.builder().id(jobId).build();
    } catch (RuntimeException exception) {
      log.warn("Job {} could not be loaded for an application response: {}", jobId, exception.getMessage());
      return JobResponse.builder().id(jobId).build();
    }
  }

  private CompanyResponse companyOrStub(Long companyId) {
    if (companyId == null) {
      return null;
    }
    try {
      CompanyResponse company = companyClient.getById(companyId);
      if (company != null && company.getId() == null) {
        company.setId(companyId);
      }
      return company != null ? company : CompanyResponse.builder().id(companyId).build();
    } catch (RuntimeException exception) {
      log.warn("Company {} could not be loaded for an application response: {}", companyId, exception.getMessage());
      return CompanyResponse.builder().id(companyId).build();
    }
  }

  private UserResponse userOrStub(Long userId) {
    if (userId == null) {
      return null;
    }
    try {
      UserResponse user = userClient.getById(userId);
      return user != null ? user : UserResponse.builder().id(userId).build();
    } catch (RuntimeException exception) {
      log.warn("User {} could not be loaded for an application response: {}", userId, exception.getMessage());
      return UserResponse.builder().id(userId).build();
    }
  }

  private String limit(String value, int max) {
    if (value == null || value.length() <= max) {
      return value;
    }
    return value.substring(0, max);
  }

  private void assertEmployer(Application application, Long employerId) {
    if(!application.getEmployerId().equals(employerId)) {
      throw new RuntimeException("You're not authorized to update this application");
    }
  }

  private void assertCandidate(Application application, Long candidateId) {
    if(!application.getCandidateId().equals(candidateId)) {
      throw new RuntimeException("You're not authorized to update this application");
    }
  }

  private static final class RemoteCache {
    private final Map<Long, JobResponse> jobs = new HashMap<>();
    private final Map<Long, CompanyResponse> companies = new HashMap<>();
    private final Map<Long, UserResponse> users = new HashMap<>();

    private JobResponse job(Long id, java.util.function.Supplier<JobResponse> loader) {
      if (id == null) {
        return null;
      }
      return jobs.computeIfAbsent(id, ignored -> loader.get());
    }

    private CompanyResponse company(Long id, java.util.function.Supplier<CompanyResponse> loader) {
      if (id == null) {
        return null;
      }
      return companies.computeIfAbsent(id, ignored -> loader.get());
    }

    private UserResponse user(Long id, java.util.function.Supplier<UserResponse> loader) {
      if (id == null) {
        return null;
      }
      return users.computeIfAbsent(id, ignored -> loader.get());
    }
  }
}
