package com.ritik.job.repository;

import com.ritik.job.modal.WorkExperience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkExperienceRepository extends JpaRepository<WorkExperience, Long> {

  List<WorkExperience> findByResume_IdOrderByDisplayOrderAsc(Long resumeId);

}
