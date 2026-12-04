package com.ritik.job.service;

import com.ritik.job.domain.CompanyStatus;
import com.ritik.job.domain.CompanyType;
import com.ritik.job.domain.IndustryType;
import com.ritik.job.dto.request.CompanyRequest;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.modal.Company;

import java.util.List;

public interface CompanyService {

  CompanyResponse createCompany(Long ownerId, CompanyRequest request) throws Exception;

  CompanyResponse getCompanyById(Long id) throws Exception;

  CompanyResponse getMyCompany(Long ownerId) throws Exception;

  List<CompanyResponse> getAllCompanies(CompanyType companyType, IndustryType industryType, CompanyStatus status) throws Exception;

  CompanyResponse updateCompany(Long companyId, Long ownerId, CompanyRequest request) throws Exception;

  CompanyResponse verifyCompany(Long companyId) throws Exception;

  void deleteCompany(Long companyId, Long ownerId) throws Exception;

  CompanyResponse deactivateCompany(Long companyId) throws Exception;

  Company getCompanyEntityById(Long companyId) throws Exception;

}
