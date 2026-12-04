package com.ritik.job.service.impl;

import com.ritik.job.client.job.JobClient;
import com.ritik.job.client.support.DownstreamServiceException;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.modal.SavedJob;
import com.ritik.job.payload.SavedJobRequest;
import com.ritik.job.repository.SavedJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SavedJobServiceImplTest {

  @Mock
  private SavedJobRepository savedJobRepository;
  @Mock
  private JobClient jobClient;

  private SavedJobServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new SavedJobServiceImpl(savedJobRepository, jobClient);
  }

  @Test
  void saveRejectsAMissingJob() {
    when(savedJobRepository.existsByCandidateIdAndJobId(4L, 9L)).thenReturn(false);
    when(jobClient.getById(9L)).thenThrow(new DownstreamServiceException(500, "Job not found!"));
    SavedJobRequest request = new SavedJobRequest();
    request.setJobId(9L);

    Exception exception = assertThrows(Exception.class, () -> service.saveJob(4L, request));

    assertEquals("Job not found", exception.getMessage());
    verify(savedJobRepository, never()).save(any());
  }

  @Test
  void savePersistsAnExistingJob() throws Exception {
    when(savedJobRepository.existsByCandidateIdAndJobId(4L, 9L)).thenReturn(false);
    when(jobClient.getById(9L)).thenReturn(JobResponse.builder().id(9L).build());
    when(savedJobRepository.save(any(SavedJob.class))).thenAnswer(invocation -> invocation.getArgument(0));
    SavedJobRequest request = new SavedJobRequest();
    request.setJobId(9L);

    service.saveJob(4L, request);

    verify(savedJobRepository).save(any(SavedJob.class));
  }
}
