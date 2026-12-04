package com.ritik.job.mapper;

import com.ritik.job.dto.response.ApplicationNoteResponse;
import com.ritik.job.dto.response.ApplicationResponse;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.modal.Application;
import com.ritik.job.modal.ApplicationNote;
import com.ritik.job.payload.CreateApplicationRequest;

import java.util.List;

public class ApplicationMapper {

  public static Application toEntity(CreateApplicationRequest request,
                                     Long candidateId,
                                     Long companyId,
                                     Long employerId) {
    if(request == null) return null;

    return Application.builder()
      .candidateId(candidateId)
      .companyId(companyId)
      .employerId(employerId)
      .resumeId(request.getResumeId())
      .coverLetter(request.getCoverLetter())
      .expectedSalary(request.getExpectedSalary())
      .availableFrom(request.getAvailableFrom())
      .jobId(request.getJobId())
      .build();
  }

  public static ApplicationResponse toResponse(Application application,
                                               JobResponse jobResponse,
                                               CompanyResponse companyResponse,
                                               UserResponse candidate,
                                               List<ApplicationNote> notes) {
//                                               ApplicationScreen screening) {
    if(application == null) return null;

    return ApplicationResponse.builder()
      .id(application.getId())
      .candidate(candidate)
      .job(jobResponse)
      .company(companyResponse)
      .employerId(application.getEmployerId())
      .resumeId(application.getResumeId())
      .status(application.getStatus())
      .coverLetter(application.getCoverLetter())
      .expectedSalary(application.getExpectedSalary())
      .availableFrom(application.getAvailableFrom())
      .appliedAt(application.getAppliedAt())
      .withdrawnAt(application.getWithDrawnAt())
      .withdrawnReason(application.getWithDrawnReason())
      .isStarred(application.getIsStarred())
      .aiScore(application.getAiScore())
      .aiShortListStatus(application.getAiShortListStatus())
      .updatedAt(application.getUpdatedAt())
      .notes(notes.stream().map(ApplicationMapper::toNoteResponse).toList())
      .build();
  }

  public static ApplicationNoteResponse toNoteResponse(ApplicationNote note) {
    return ApplicationNoteResponse.builder()
      .id(note.getId())
      .addedByUserId(note.getAddedByUserId())
      .content(note.getContent())
      .createdAt(note.getCreatedAt())
      .build();
  }
}
