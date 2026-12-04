package com.ritik.job.service.impl;

import com.ritik.job.client.company.CompanyClient;
import com.ritik.job.client.support.DownstreamServiceException;
import com.ritik.job.domain.ExperienceLevel;
import com.ritik.job.domain.JobStatus;
import com.ritik.job.domain.JobType;
import com.ritik.job.domain.WorkMode;
import com.ritik.job.dto.request.JobRequest;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.modal.Job;
import com.ritik.job.modal.JobCategory;
import com.ritik.job.repository.JobRepository;
import com.ritik.job.service.JobCategoryService;
import com.ritik.job.service.JobSkillService;
import com.ritik.job.service.JobTagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

  @Mock
  private JobRepository jobRepository;
  @Mock
  private JobCategoryService jobCategoryService;
  @Mock
  private JobSkillService jobSkillService;
  @Mock
  private JobTagService jobTagService;
  @Mock
  private CompanyClient companyClient;

  private JobServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new JobServiceImpl(jobRepository, jobCategoryService, jobSkillService, jobTagService, companyClient);
  }

  @Test
  void createStoresTheEmployerCompany() throws Exception {
    when(companyClient.getMine(7L)).thenReturn(CompanyResponse.builder().id(42L).name("Acme").build());
    when(companyClient.getById(42L)).thenReturn(CompanyResponse.builder().id(42L).name("Acme").build());
    when(jobCategoryService.getJobCategoryEntityById(3L)).thenReturn(new JobCategory());
    when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> invocation.getArgument(0));

    service.createJob(7L, JobRequest.builder()
      .title("Engineer")
      .description("Build services")
      .requirements("Java")
      .categoryId(3L)
      .jobType(JobType.FULL_TIME)
      .workMode(WorkMode.REMOTE)
      .experienceLevel(ExperienceLevel.MID_LEVEL)
      .build());

    ArgumentCaptor<Job> saved = ArgumentCaptor.forClass(Job.class);
    verify(jobRepository).save(saved.capture());
    assertEquals(42L, saved.getValue().getCompanyId());
    assertEquals(7L, saved.getValue().getEmployerId());
    assertEquals(JobStatus.DRAFT, saved.getValue().getStatus());
  }

  @Test
  void createRequiresARegisteredCompany() {
    when(companyClient.getMine(7L)).thenThrow(new DownstreamServiceException(404, "Company not found"));

    Exception exception = assertThrows(Exception.class, () -> service.createJob(7L, new JobRequest()));

    assertEquals("Register a company before posting a job", exception.getMessage());
  }
}
