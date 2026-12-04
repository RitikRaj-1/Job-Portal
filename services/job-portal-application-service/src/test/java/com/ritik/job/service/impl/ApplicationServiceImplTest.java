package com.ritik.job.service.impl;

import com.ritik.job.client.ai.AiApplicationClient;
import com.ritik.job.client.company.CompanyClient;
import com.ritik.job.client.job.JobClient;
import com.ritik.job.client.resume.ResumeClient;
import com.ritik.job.client.user.UserClient;
import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.domain.JobStatus;
import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.event.ApplicationEventPublisher;
import com.ritik.job.modal.Application;
import com.ritik.job.payload.CreateApplicationRequest;
import com.ritik.job.repository.ApplicationNoteRepository;
import com.ritik.job.repository.ApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

  @Mock
  private ApplicationRepository applicationRepository;
  @Mock
  private ApplicationNoteRepository applicationNoteRepository;
  @Mock
  private JobClient jobClient;
  @Mock
  private ResumeClient resumeClient;
  @Mock
  private UserClient userClient;
  @Mock
  private CompanyClient companyClient;
  @Mock
  private AiApplicationClient aiApplicationClient;
  @Mock
  private ApplicationEventPublisher applicationEventPublisher;
  @Mock
  private ApplicationScreeningService applicationScreeningService;

  private ApplicationServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new ApplicationServiceImpl(
      applicationRepository,
      applicationNoteRepository,
      jobClient,
      resumeClient,
      userClient,
      companyClient,
      aiApplicationClient,
      applicationEventPublisher,
      applicationScreeningService
    );
  }

  @Test
  void createUsesTheJobCompanyAndEmployer() throws Exception {
    when(applicationRepository.existsByCandidateIdAndJobId(4L, 9L)).thenReturn(false);
    when(jobClient.getById(9L)).thenReturn(openJob());
    when(resumeClient.getById(3L, 4L)).thenReturn(ResumeResponse.builder().id(3L).candidateId(4L).build());
    when(userClient.getById(4L)).thenReturn(UserResponse.builder().id(4L).fullName("Ada").email("ada@example.com").build());
    when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> {
      Application application = invocation.getArgument(0);
      application.setId(15L);
      return application;
    });
    when(applicationNoteRepository.findByApplicationId(15L)).thenReturn(List.of());
    when(companyClient.getById(8L)).thenReturn(CompanyResponse.builder().id(8L).name("Acme").build());

    CreateApplicationRequest request = CreateApplicationRequest.builder()
      .jobId(9L)
      .resumeId(3L)
      .coverLetter("I am interested")
      .build();

    service.createApplication(4L, request);

    ArgumentCaptor<Application> saved = ArgumentCaptor.forClass(Application.class);
    verify(applicationRepository).save(saved.capture());
    assertEquals(8L, saved.getValue().getCompanyId());
    assertEquals(6L, saved.getValue().getEmployerId());
    assertEquals("I am interested", saved.getValue().getCoverLetter());
    verify(aiApplicationClient, never()).generateCoverLetter(any());
    verify(applicationEventPublisher).publishSubmitted(saved.getValue());
    verify(applicationScreeningService).screen(15L);
  }

  @Test
  void createGeneratesACoverLetterWhenTheCandidateDidNotSupplyOne() throws Exception {
    when(applicationRepository.existsByCandidateIdAndJobId(4L, 9L)).thenReturn(false);
    when(jobClient.getById(9L)).thenReturn(openJob());
    when(resumeClient.getById(3L, 4L)).thenReturn(ResumeResponse.builder().id(3L).candidateId(4L).summary("Backend engineer").build());
    when(userClient.getById(4L)).thenReturn(UserResponse.builder().id(4L).fullName("Ada").build());
    when(aiApplicationClient.generateCoverLetter(any())).thenReturn(AiTextResponse.builder().content("Generated letter").build());
    when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> {
      Application application = invocation.getArgument(0);
      application.setId(15L);
      return application;
    });
    when(applicationNoteRepository.findByApplicationId(15L)).thenReturn(List.of());
    when(companyClient.getById(8L)).thenReturn(CompanyResponse.builder().id(8L).name("Acme").build());

    service.createApplication(4L, CreateApplicationRequest.builder().jobId(9L).resumeId(3L).build());

    ArgumentCaptor<Application> saved = ArgumentCaptor.forClass(Application.class);
    verify(applicationRepository).save(saved.capture());
    assertEquals("Generated letter", saved.getValue().getCoverLetter());
  }

  @Test
  void createRejectsAJobThatIsNotOpen() {
    when(applicationRepository.existsByCandidateIdAndJobId(4L, 9L)).thenReturn(false);
    when(jobClient.getById(9L)).thenReturn(JobResponse.builder()
      .id(9L)
      .jobStatus(JobStatus.DRAFT)
      .active(true)
      .company(CompanyResponse.builder().id(8L).build())
      .employerId(6L)
      .build());

    Exception exception = assertThrows(Exception.class, () ->
      service.createApplication(4L, CreateApplicationRequest.builder().jobId(9L).resumeId(3L).build()));

    assertEquals("This job is not open for applications", exception.getMessage());
    verify(applicationRepository, never()).save(any());
  }

  @Test
  void statusChangeIsPublishedAfterTheEmployerUpdatesIt() throws Exception {
    Application existing = Application.builder()
      .id(15L)
      .candidateId(4L)
      .employerId(6L)
      .jobId(9L)
      .companyId(8L)
      .resumeId(3L)
      .status(ApplicationStatus.PENDING)
      .build();
    when(applicationRepository.findById(15L)).thenReturn(java.util.Optional.of(existing));
    when(applicationRepository.save(existing)).thenReturn(existing);
    when(applicationNoteRepository.findByApplicationId(15L)).thenReturn(List.of());
    when(jobClient.getById(9L)).thenReturn(openJob());
    when(companyClient.getById(8L)).thenReturn(CompanyResponse.builder().id(8L).build());
    when(userClient.getById(4L)).thenReturn(UserResponse.builder().id(4L).build());

    service.updateApplication(15L, 6L, ApplicationStatus.REVIEWING);

    verify(applicationEventPublisher).publishStatusChanged(existing, ApplicationStatus.PENDING, ApplicationStatus.REVIEWING, null);
  }

  private JobResponse openJob() {
    return JobResponse.builder()
      .id(9L)
      .title("Engineer")
      .description("Build services")
      .jobStatus(JobStatus.OPEN)
      .active(true)
      .employerId(6L)
      .company(CompanyResponse.builder().id(8L).name("Acme").build())
      .build();
  }
}
