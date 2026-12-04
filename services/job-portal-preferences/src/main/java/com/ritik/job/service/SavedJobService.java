package com.ritik.job.service;

import com.ritik.job.dto.response.SavedJobResponse;
import com.ritik.job.payload.SavedJobRequest;

import java.util.List;

public interface SavedJobService {

  SavedJobResponse saveJob(Long candidateId, SavedJobRequest request) throws Exception;

  void unsaveJob(Long candidateId, Long jobId) throws Exception;

  List<SavedJobResponse> getSavedJob(Long candidateId);

  boolean isSaved(Long candidateId, Long jobId);
}
