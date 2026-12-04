package com.ritik.job.repository;

import com.ritik.job.modal.JobCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobCategoryRepository extends JpaRepository<JobCategory, Long> {

  boolean existsByName(String name);

  boolean existsBySlug(String slug);

  List<JobCategory> findByActiveTrue();
}
