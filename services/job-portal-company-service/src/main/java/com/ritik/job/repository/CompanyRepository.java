package com.ritik.job.repository;

import com.ritik.job.domain.CompanyStatus;
import com.ritik.job.domain.CompanyType;
import com.ritik.job.domain.IndustryType;
import com.ritik.job.modal.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

  Optional<Company> findByOwnerId(Long ownerId);

  boolean existsByOwnerId(Long ownerId);

  boolean existsByName(String name);

  boolean existsBySlug(String slug);

  boolean existsByRegistrationNumber(String registrationNumber);

  @Query(
    "Select c From Company c where " +
    "(:companyType Is Null OR c.companyType = :companyType) AND " +
    "(:industryType Is Null OR c.industryType = :industryType) AND " +
    "(:status Is Null OR c.status = :status)"
  )
  List<Company> findByFilters(
    @Param("companyType")CompanyType companyType,
    @Param("industryType") IndustryType industryType,
    @Param("status")CompanyStatus status
    );
}
