package com.ritik.job.service.impl;

import com.ritik.job.domain.CompanyStatus;
import com.ritik.job.domain.CompanyType;
import com.ritik.job.domain.IndustryType;
import com.ritik.job.dto.request.CompanyRequest;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.SocialLinkResponse;
import com.ritik.job.mapper.CompanyMapper;
import com.ritik.job.modal.Company;
import com.ritik.job.modal.SocialLink;
import com.ritik.job.repository.CompanyRepository;
import com.ritik.job.service.CompanyService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class CompanyServiceImpl implements CompanyService {

  private final CompanyRepository companyRepository;

  public CompanyServiceImpl(CompanyRepository companyRepository) {
    this.companyRepository = companyRepository;
  }

  @Override
  public CompanyResponse createCompany(Long ownerId, CompanyRequest request) throws Exception {

    if(companyRepository.existsByOwnerId(ownerId)) {
      throw new Exception("You already have a company registered. " +
        "Only one company per account is allowed.");
    }
    if(companyRepository.existsByName(request.getName())) {
      throw new Exception("Company already exists. " +
        "Please choose a different name.");
    }
    if(request.getRegistrationNumber() != null && companyRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
      throw new Exception("Company already exists. " +
        "Please choose a different registration number.");
    }
    String slug = generateUniqueSlug(request.getName());
    Company company = Company.builder()
      .name(request.getName())
      .slug(slug)
      .tagLine(request.getTagline())
      .description(request.getDescription())
      .logoUrl(request.getLogoUrl())
      .coverImageUrl(request.getCoverImageUrl())
      .website(request.getWebsite())
      .email(request.getEmail())
      .phone(request.getPhone())
      .foundedYear(request.getFoundedYear())
      .companySize(request.getCompanySize())
      .companyType(request.getCompanyType())
      .industryType(request.getIndustryType())
      .registrationNumber(request.getRegistrationNumber())
      .ownerId(ownerId)
      .socialLinks(mapToSocialLinks(request.getSocialLinks()))
      .build();

    Company savedCompany = companyRepository.save(company);

    return CompanyMapper.toResponse(savedCompany);
  }

  @Override
  public CompanyResponse getCompanyById(Long id) throws Exception {
    Company company = companyRepository.findById(id).orElseThrow(() -> new Exception("Company not found with id."));
    return CompanyMapper.toResponse(company);
  }

  @Override
  public CompanyResponse getMyCompany(Long ownerId) throws Exception {
    Company company = companyRepository.findByOwnerId(ownerId).orElseThrow(() -> new Exception("Company not found for ownerId: " + ownerId));
    return CompanyMapper.toResponse(company);
  }

  @Override
  public List<CompanyResponse> getAllCompanies(CompanyType companyType, IndustryType industryType, CompanyStatus status) throws Exception {
    List<Company> companies = companyRepository.findByFilters(companyType, industryType, status);
    if(companies.isEmpty()) {
      throw new Exception("No such Company exists.");
    }

    return companies.stream().map(CompanyMapper::toResponse).toList();
  }

  @Override
  public CompanyResponse updateCompany(Long companyId, Long ownerId, CompanyRequest request) throws Exception {

    Company company = getCompanyEntityById(companyId);
    if(!company.getName().equals(request.getName())
      && companyRepository.existsByName(request.getName())){
      throw new Exception("Company name already exists.Choose a different name.");
    }
    if(request.getRegistrationNumber() != null
      && !company.getRegistrationNumber().equals(request.getRegistrationNumber())
      && companyRepository.existsByRegistrationNumber(request.getName())){
      throw new Exception("Company already exists.");
    }

    if (request.getName() != null)
      company.setName(request.getName());

    if (request.getTagline() != null)
      company.setTagLine(request.getTagline());

    if (request.getDescription() != null)
      company.setDescription(request.getDescription());

    if (request.getLogoUrl() != null)
      company.setLogoUrl(request.getLogoUrl());

    if (request.getCoverImageUrl() != null)
      company.setCoverImageUrl(request.getCoverImageUrl());

    if (request.getWebsite() != null)
      company.setWebsite(request.getWebsite());

    if (request.getEmail() != null)
      company.setEmail(request.getEmail());

    if (request.getPhone() != null)
      company.setPhone(request.getPhone());

    if (request.getFoundedYear() != null)
      company.setFoundedYear(request.getFoundedYear());

    if (request.getCompanySize() != null)
      company.setCompanySize(request.getCompanySize());

    if (request.getCompanyType() != null)
      company.setCompanyType(request.getCompanyType());

    if (request.getIndustryType() != null)
      company.setIndustryType(request.getIndustryType());

    if (request.getRegistrationNumber() != null)
      company.setRegistrationNumber(request.getRegistrationNumber());

    if (request.getSocialLinks() != null)
      company.setSocialLinks(mapToSocialLinks(request.getSocialLinks()));

    return CompanyMapper.toResponse(companyRepository.save(company));
  }

  @Override
  public CompanyResponse verifyCompany(Long companyId) throws Exception {
    Company company = getCompanyEntityById(companyId);
    company.setVerified(true);
    company.setStatus(CompanyStatus.ACTIVE);
    return CompanyMapper.toResponse(companyRepository.save(company));
  }

  @Override
  public void deleteCompany(Long companyId, Long ownerId) throws Exception {
    Company company = getCompanyEntityById(companyId);
    assertOwner(company, ownerId);
    companyRepository.delete(company);
  }

  private void assertOwner(Company company, Long ownerId) throws Exception {
    if(!Objects.equals(company.getOwnerId(), ownerId)) {
      throw new Exception("You are not the owner of this company.");
    }
  }

  @Override
  public CompanyResponse deactivateCompany(Long companyId) throws Exception {
    Company company = getCompanyEntityById(companyId);
    company.setVerified(false);
    company.setStatus(CompanyStatus.SUSPENDED);
    return CompanyMapper.toResponse(companyRepository.save(company));
  }

  @Override
  public Company getCompanyEntityById(Long companyId) throws Exception {
    return companyRepository.findById(companyId).orElseThrow(() -> new Exception("No such company found."));
  }

  private String generateUniqueSlug(String name) {
    String base = name.toLowerCase()
      .replaceAll("[^a-z0-9\\s+]", "").trim().replaceAll("[\\s+]+","-");

    if(!companyRepository.existsBySlug(base)) {
      return base;
    }

    int count=1;
    while(companyRepository.existsBySlug(base + "-" + count)) {
      count++;
    }
    return base + "-" + count;
  }

  private List<SocialLink> mapToSocialLinks(List<SocialLinkResponse> socialLinkResponses) {
    if(socialLinkResponses == null || socialLinkResponses.isEmpty()) {
      return new ArrayList<>();
    }

    return socialLinkResponses.stream().map(x -> SocialLink
      .builder()
      .platform(x.getPlatform())
      .url(x.getUrl())
      .build()).toList();
  }
}
