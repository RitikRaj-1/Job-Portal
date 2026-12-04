package com.ritik.job.modal;

import com.ritik.job.domain.AIShortListStatus;
import com.ritik.job.domain.ApplicationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@Table(name = "applications")
public class Application {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  @Column(nullable = false)
  private Long candidateId;

  @Column(nullable = false)
  private Long jobId;

  @Column(nullable = false)
  private Long companyId;

  @Column(nullable = false)
  private Long employerId;

  @Column(nullable = false)
  private Long resumeId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  @Builder.Default
  private ApplicationStatus status = ApplicationStatus.PENDING;

  @Column(columnDefinition = "TEXT")
  private String coverLetter;

  private BigDecimal expectedSalary;

  private LocalDate availableFrom;

  private Boolean isStarred = false;

  @Column
  private Integer aiScore;

  private AIShortListStatus aiShortListStatus;

  private LocalDateTime withDrawnAt;

  private String withDrawnReason;

  @CreationTimestamp
  @Column(nullable = false)
  private LocalDateTime appliedAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;
}
