package com.ritik.job.service;

import com.ritik.job.dto.response.EducationResponse;
import com.ritik.job.payload.AddEducationRequest;

import java.util.List;

public interface EducationService {

  EducationResponse addEducation(Long resumeId, Long candidateId, AddEducationRequest request) throws Exception;

  List<EducationResponse> getEducations(Long resumeId);

  EducationResponse updateEducation(Long educationId, Long resumeId, Long candidateId, AddEducationRequest request) throws Exception;

  void deleteEducation(Long educationId, Long resumeId, Long candidateId) throws Exception;
}
