package com.ritik.job.repository;

import com.ritik.job.domain.AIShortListStatus;
import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.modal.Application;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ApplicationSpecification {

  public static Specification<Application> forCompanyWithFilters(Long companyId,
                                                                 Long jobId,
                                                                 ApplicationStatus status,
                                                                 boolean isStarred,
                                                                 Integer minAIScore,
                                                                 AIShortListStatus aiShortListStatus) {
    return (root, query, criteriaBuilder) -> {
      List<Predicate> predicates = new ArrayList<>();

      if(companyId != null) predicates.add(criteriaBuilder.equal(root.get("companyId"), companyId));

      if(jobId != null) predicates.add(criteriaBuilder.equal(root.get("jobId"), jobId));

      if(status != null) predicates.add(criteriaBuilder.equal(root.get("status"), status));

      if(isStarred) predicates.add(criteriaBuilder.equal(root.get("isStarred"), isStarred));

      if(aiShortListStatus != null) predicates.add(criteriaBuilder.equal(root.get("aiShortListStatus"), aiShortListStatus));

      if(minAIScore != null) predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("aiScore"), minAIScore));

      return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    };
  }
}
