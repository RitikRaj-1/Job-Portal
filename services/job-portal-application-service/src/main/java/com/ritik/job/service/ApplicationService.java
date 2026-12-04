package com.ritik.job.service;

import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.dto.response.ApplicationResponse;
import com.ritik.job.modal.Application;
import com.ritik.job.payload.CompanyApplicationFilterRequest;
import com.ritik.job.payload.CreateApplicationRequest;
import com.ritik.job.payload.WithdrawApplicationRequest;

import java.util.List;

public interface ApplicationService {

  ApplicationResponse createApplication(Long candidateId, CreateApplicationRequest request) throws Exception;

  ApplicationResponse getApplicationById(Long id) throws Exception;

  List<ApplicationResponse> getMyApplications(Long candidateId);

  List<ApplicationResponse> getApplicationsForCompany(Long userId, CompanyApplicationFilterRequest request) throws Exception;

  List<ApplicationResponse> getApplicationsForJob(Long jobId);

  ApplicationResponse updateApplication(Long applicationId, Long employerId, ApplicationStatus status) throws Exception;

  void deleteApplication(Long candidateId, Long applicationId, WithdrawApplicationRequest request) throws Exception;

  ApplicationResponse withdraw(Long applicationId, Long candidateId, WithdrawApplicationRequest request) throws Exception;

  ApplicationResponse toggleStar(Long applicationId, Long employerId) throws Exception;

  Application getApplicationEntity(Long id) throws Exception;
}
