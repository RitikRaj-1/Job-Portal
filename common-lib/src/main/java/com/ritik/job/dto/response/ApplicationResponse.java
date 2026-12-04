package com.ritik.job.dto.response;

import com.ritik.job.domain.AIShortListStatus;
import com.ritik.job.domain.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApplicationResponse {

  private Long id;
  private UserResponse candidate;
  private Long employerId;

  private JobResponse job;
  private CompanyResponse company;

  private ApplicationStatus status;

  // Submission content
  private Long resumeId;
  private String coverLetter;

  // Candidate preferences
  private BigDecimal expectedSalary;
  private LocalDate availableFrom;

  // Tracking
  private Boolean isStarred;

// Todo
// private List<ApplicationNoteResponse> notes;

  // Withdrawal
  private LocalDateTime withdrawnAt;
  private String withdrawnReason;

  private LocalDateTime appliedAt;
  private LocalDateTime updatedAt;

  // Filled after background scoring. Null until the AI service returns a score.
  private Integer aiScore;
  private AIShortListStatus aiShortListStatus;
  private List<ApplicationNoteResponse> notes;
}
