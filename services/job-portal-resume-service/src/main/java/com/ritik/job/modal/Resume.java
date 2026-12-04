package com.ritik.job.modal;

import com.ritik.job.domain.ResumeTemplate;
import com.ritik.job.domain.ResumeVisibility;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "resumes")
public class Resume {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  @Column(nullable = false)
  private Long candidateId;

  @Column(nullable = false)
  private String title;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ResumeTemplate template = ResumeTemplate.PROFESSIONAL;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ResumeVisibility visibility = ResumeVisibility.PUBLIC;

  @Column(nullable = false)
  private Boolean isDefault = false;

  @Embedded
  private PersonalInfo personalInfo;

  private String summary;

  private Integer completionScore;

  private Boolean isActive = true;

  @CreationTimestamp
  @Column(nullable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;
}
