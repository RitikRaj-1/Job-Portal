package com.ritik.job.service;

import com.ritik.job.dto.response.PersonalInfoResponse;
import com.ritik.job.dto.response.ResumeResponse;
import com.ritik.job.modal.Resume;
import com.ritik.job.payload.CreateResumeRequest;

import java.util.List;

public interface ResumeService {

  ResumeResponse createResume(Long candidateId, CreateResumeRequest request);

  ResumeResponse getResumeById(Long resumeId, Long candidateId) throws Exception;

  List<ResumeResponse> getMyResumes(Long candidateId);

  ResumeResponse updatePersonalInfo(Long resumeId, Long candidateId, PersonalInfoResponse request) throws Exception;

  ResumeResponse updateSummary(Long resumeId, Long candidateId, String summary) throws Exception;

  ResumeResponse setDefaultResume(Long resumeId, Long candidateId) throws Exception;

  void deleteResume(Long resumeId, Long candidateId) throws Exception;

  Resume getResumeEntityById(Long resumeId) throws Exception;
}
