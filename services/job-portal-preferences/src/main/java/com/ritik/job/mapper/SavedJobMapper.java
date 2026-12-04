package com.ritik.job.mapper;

import com.ritik.job.dto.response.SavedJobResponse;
import com.ritik.job.modal.SavedJob;

public class SavedJobMapper {

  public static SavedJobResponse toSavedJobResponse(SavedJob savedJob) {
    return SavedJobResponse.builder()
      .id(savedJob.getId())
      .candidateId(savedJob.getCandidateId())
      .jobId(savedJob.getJobId())
      .savedAt(savedJob.getSavedAt())
      .build();
  }
}
