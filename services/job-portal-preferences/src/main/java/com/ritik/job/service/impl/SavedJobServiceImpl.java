package com.ritik.job.service.impl;

import com.ritik.job.client.job.JobClient;
import com.ritik.job.client.support.DownstreamServiceException;
import com.ritik.job.dto.response.SavedJobResponse;
import com.ritik.job.mapper.SavedJobMapper;
import com.ritik.job.modal.SavedJob;
import com.ritik.job.payload.SavedJobRequest;
import com.ritik.job.repository.SavedJobRepository;
import com.ritik.job.service.SavedJobService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class SavedJobServiceImpl implements SavedJobService {

  private final SavedJobRepository savedJobRepository;

  private final JobClient jobClient;

  public SavedJobServiceImpl(SavedJobRepository savedJobRepository, JobClient jobClient) {
    this.savedJobRepository = savedJobRepository;
    this.jobClient = jobClient;
  }

  @Override
  public SavedJobResponse saveJob(Long candidateId, SavedJobRequest request) throws Exception {
    if(savedJobRepository.existsByCandidateIdAndJobId(candidateId, request.getJobId())) {
      throw new Exception("Job already saved");
    }
    requireJob(request.getJobId());

    SavedJob job = SavedJob.builder()
      .candidateId(candidateId)
      .jobId(request.getJobId())
      .build();

    SavedJob saved = savedJobRepository.save(job);
    return SavedJobMapper.toSavedJobResponse(saved);
  }

  @Override
  public void unsaveJob(Long candidateId, Long savedJobId) throws Exception {
    SavedJob savedJob = savedJobRepository.findById(savedJobId).orElseThrow(() -> new Exception("Job not found!"));
    if(!(Objects.equals(savedJob.getCandidateId(), candidateId))) {
      throw new Exception("Job not saved");
    }
    savedJobRepository.delete(savedJob);
  }

  @Override
  public List<SavedJobResponse> getSavedJob(Long candidateId) {
    return savedJobRepository.findByCandidateId(candidateId).stream().map(SavedJobMapper::toSavedJobResponse).toList();
  }

  @Override
  public boolean isSaved(Long candidateId, Long jobId) {
    return savedJobRepository.existsByCandidateIdAndJobId(candidateId, jobId);
  }

  private void requireJob(Long jobId) throws Exception {
    try {
      if (jobClient.getById(jobId) == null) {
        throw new Exception("Job not found");
      }
    } catch (DownstreamServiceException exception) {
      if (exception.indicatesNotFound()) {
        throw new Exception("Job not found");
      }
      throw exception;
    }
  }
}
