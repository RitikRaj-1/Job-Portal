package com.ritik.job.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationSubmittedEvent {

  private String eventId;
  private Long applicationId;
  private Long candidateId;
  private String candidateEmail;
  private String candidateName;
  private String jobTitle;
  private String companyName;
  private String companyEmail;
  private LocalDateTime submittedAt;
}
