package com.ritik.job.modal;

import com.ritik.job.domain.ExperienceLevel;
import com.ritik.job.domain.JobStatus;
import com.ritik.job.domain.JobType;
import com.ritik.job.domain.WorkMode;
import com.ritik.job.modal.embeddable.JobLocation;
import com.ritik.job.modal.embeddable.SalaryRange;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "jobs")
public class Job {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(nullable = false)
  private String description;

  @Column(nullable = false)
  private String requirements;

  private String responsibilities;

  private String benefits;

  @Column(nullable = false)
  private Long companyId;

  @Column(nullable = false)
  private Long employerId;

  @Embedded
  private JobLocation location;

  @Embedded
  private SalaryRange salaryRange;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private JobType jobType;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private WorkMode workMode;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ExperienceLevel experienceLevel;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private JobStatus status = JobStatus.DRAFT;

  private Integer openings;

  private LocalDate applicationDeadLine;

  private LocalDate expiresAt;

  private Boolean active = true;

  private LocalDateTime publishedAt;

  private LocalDateTime closedAt;

  @ManyToOne
  private JobCategory category;

  @ManyToMany
  private Set<JobSkill> skills;

  @ManyToMany
  private Set<JobTag> tags;

  @CreationTimestamp
  @Column(nullable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;
}
