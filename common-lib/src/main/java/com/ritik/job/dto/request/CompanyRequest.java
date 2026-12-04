package com.ritik.job.dto.request;

import com.ritik.job.domain.CompanySize;
import com.ritik.job.domain.CompanyType;
import com.ritik.job.domain.IndustryType;
import com.ritik.job.dto.response.SocialLinkResponse;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyRequest {

  @NotBlank(message = "company name is required")
  private String name;

  private String tagline;

  private String description;

  private String logoUrl;

  private String coverImageUrl;

  @Pattern(regexp = "^(https?://).*", message = "Website must be a valid URL")
  private String website;

  @Email(message = "Company email must be valid")
  private String email;

  private String phone;

  @Min(value = 1800, message = "Founded year seems too old")
  @Max(value = 2100, message = "Founded year is invalid")
  private Integer foundedYear;

  @NotNull(message = "Company size is required")
  private CompanySize companySize;

  @NotNull(message = "Company type is required")
  private CompanyType companyType;

  @NotNull(message = "Industry type is required")
  private IndustryType industryType;

  /** Official company registration / CIN number for verification. */
  private String registrationNumber;

  private List<SocialLinkResponse> socialLinks;
}
