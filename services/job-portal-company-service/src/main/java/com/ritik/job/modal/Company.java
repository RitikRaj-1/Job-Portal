package com.ritik.job.modal;

import com.ritik.job.domain.CompanySize;
import com.ritik.job.domain.CompanyStatus;
import com.ritik.job.domain.CompanyType;
import com.ritik.job.domain.IndustryType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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
import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "companies")
public class Company {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true, nullable = false)
  private String name;

  @Column(unique = true, nullable = false)
  private String slug;

  private String tagLine;

  private String description;

  private String email;

  private String phone;

  private String logoUrl;

  private String website;

  private String coverImageUrl;

  private Integer foundedYear;

  @Enumerated(EnumType.STRING)
  private CompanySize companySize;

  @Enumerated(EnumType.STRING)
  private CompanyType companyType;

  @Enumerated(EnumType.STRING)
  private IndustryType industryType;

  @Enumerated(EnumType.STRING)
  private CompanyStatus status;

  private boolean isVerified = false;

  @Column(unique = true)
  private String registrationNumber;

  @Column(nullable = false, unique = true)
  private Long ownerId;

  @ElementCollection(fetch = FetchType.EAGER)
  private List<SocialLink> socialLinks = new ArrayList<>();

  private Boolean active = true;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @UpdateTimestamp
  @Column(nullable = false)
  private LocalDateTime updatedAt;
}
