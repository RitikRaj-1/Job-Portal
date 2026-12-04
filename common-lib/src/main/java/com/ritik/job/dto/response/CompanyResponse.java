package com.ritik.job.dto.response;

import com.ritik.job.domain.CompanySize;
import com.ritik.job.domain.CompanyStatus;
import com.ritik.job.domain.CompanyType;
import com.ritik.job.domain.IndustryType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {

  private Long id;
  private String name;
  private String slug;
  private String tagline;
  private String description;
  private String logoUrl;
  private String coverImageUrl;
  private String website;
  private String email;
  private String phone;
  private Integer foundedYear;

  private CompanySize companySize;
  private CompanyType companyType;
  private IndustryType industryType;
  private CompanyStatus status;
  private Boolean active;

  private Long ownerId;

  private List<SocialLinkResponse> socialLinks;

  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime verifiedAt;
}
