package com.ritik.job.repository;

import com.ritik.job.modal.Education;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EducationRepository extends JpaRepository<Education, Long> {

  List<Education> findByResume_IdOrderByDisplayOrderAsc(Long resumeId);
}
