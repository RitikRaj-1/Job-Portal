package com.ritik.job.service;

import com.ritik.job.dto.response.ResumeSkillResponse;
import com.ritik.job.payload.AddResumeSkillRequest;

import java.util.List;

public interface ResumeSkillService {

  ResumeSkillResponse addSkill(Long resumeId, Long candidateId, AddResumeSkillRequest request) throws Exception;

  List<ResumeSkillResponse> getSkills(Long resumeId);

  ResumeSkillResponse updateSkill(Long skillId, Long resumeId, Long candidateId, AddResumeSkillRequest request) throws Exception;

  void deleteSkill(Long skillId, Long resumeId, Long candidateId) throws Exception;
}
