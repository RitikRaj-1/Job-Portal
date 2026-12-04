package com.ritik.job.mapper;

import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.SocialLinkResponse;
import com.ritik.job.modal.Company;
import com.ritik.job.modal.SocialLink;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class CompanyMapper {

  public static CompanyResponse toResponse(Company company) {

    List<SocialLinkResponse> socialLinkResponses = company.getSocialLinks() == null ?
      Collections.emptyList()
      : company.getSocialLinks().stream().map(CompanyMapper::toSocialLinkResponse).toList();

    return CompanyResponse.builder()
      .id(company.getId())
      .name(company.getName())
      .slug(company.getSlug())
      .tagline(company.getTagLine())
      .description(company.getDescription())
      .logoUrl(company.getLogoUrl())
      .coverImageUrl(company.getCoverImageUrl())
      .website(company.getWebsite())
      .email(company.getEmail())
      .phone(company.getPhone())
      .foundedYear(company.getFoundedYear())
      .companySize(company.getCompanySize())
      .companyType(company.getCompanyType())
      .industryType(company.getIndustryType())
      .status(company.getStatus())
      .active(company.getActive())
      .ownerId(company.getOwnerId())
      .socialLinks(socialLinkResponses)
      .createdAt(company.getCreatedAt())
      .updatedAt(company.getUpdatedAt())
      .build();
  }

  public static SocialLinkResponse toSocialLinkResponse(SocialLink socialLink) {
    return SocialLinkResponse.builder()
      .url(socialLink.getUrl())
      .platform(socialLink.getPlatform())
      .build();
  }
}
