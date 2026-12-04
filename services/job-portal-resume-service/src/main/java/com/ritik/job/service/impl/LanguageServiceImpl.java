package com.ritik.job.service.impl;

import com.ritik.job.dto.response.LanguageResponse;
import com.ritik.job.mapper.ResumeMapper;
import com.ritik.job.modal.Language;
import com.ritik.job.modal.Resume;
import com.ritik.job.payload.AddLanguageRequest;
import com.ritik.job.repository.LanguageRepository;
import com.ritik.job.service.LanguageService;
import com.ritik.job.service.ResumeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LanguageServiceImpl implements LanguageService {

  private final LanguageRepository languageRepository;

  private final ResumeService resumeService;

  public LanguageServiceImpl(LanguageRepository languageRepository, ResumeService resumeService) {
    this.languageRepository = languageRepository;
    this.resumeService = resumeService;
  }

  @Override
  public LanguageResponse addLanguage(Long resumeId, Long candidateId, AddLanguageRequest request) throws Exception {
    Resume resume = resumeService.getResumeEntityById(resumeId);
    assertOwner(resume, candidateId);

    Language language = Language.builder()
      .languageName(request.getLanguageName())
      .proficiency(request.getProficiency())
      .resume(resume)
      .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
      .build();

    Language saved = languageRepository.save(language);
    return ResumeMapper.toLanguageResponse(saved);
  }

  @Override
  public List<LanguageResponse> getLanguages(Long resumeId) {
    return languageRepository.findByResume_IdOrderByDisplayOrderAsc(resumeId).stream().map(ResumeMapper::toLanguageResponse).toList();
  }

  @Override
  public LanguageResponse updateLanguage(Long languageId, Long resumeId, Long candidateId, AddLanguageRequest request) throws Exception {
    Language language = languageRepository.findById(languageId).orElseThrow(() -> new Exception("Language not found!"));
    assertOwner(language.getResume(), candidateId);

    language.setLanguageName(request.getLanguageName());
    language.setProficiency(request.getProficiency());
    if(request.getDisplayOrder() != null) request.setDisplayOrder(request.getDisplayOrder());
    return ResumeMapper.toLanguageResponse(languageRepository.save(language));
  }

  @Override
  public void deleteLanguage(Long languageId, Long resumeId, Long candidateId) throws Exception {
    Language language = languageRepository.findById(languageId).orElseThrow(() -> new Exception("Language not found!"));
    assertOwner(language.getResume(), candidateId);
    languageRepository.delete(language);
  }

  private void assertOwner(Resume resume, Long candidateId) throws Exception {
    if(!resume.getCandidateId().equals(candidateId)) {
      throw new Exception("No resume found with id");
    }
  }
}
