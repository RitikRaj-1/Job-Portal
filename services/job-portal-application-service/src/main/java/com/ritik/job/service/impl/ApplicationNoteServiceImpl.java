package com.ritik.job.service.impl;

import com.ritik.job.dto.response.ApplicationNoteResponse;
import com.ritik.job.mapper.ApplicationMapper;
import com.ritik.job.modal.Application;
import com.ritik.job.modal.ApplicationNote;
import com.ritik.job.payload.AddApplicationNoteRequest;
import com.ritik.job.repository.ApplicationNoteRepository;
import com.ritik.job.service.ApplicationNoteService;
import com.ritik.job.service.ApplicationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationNoteServiceImpl implements ApplicationNoteService {

  private final ApplicationNoteRepository applicationNoteRepository;

  private final ApplicationService applicationService;

  public ApplicationNoteServiceImpl(ApplicationNoteRepository applicationNoteRepository, ApplicationService applicationService) {
    this.applicationNoteRepository = applicationNoteRepository;
    this.applicationService = applicationService;
  }

  @Override
  public ApplicationNoteResponse addNote(Long applicationId, Long employerId, AddApplicationNoteRequest request) throws Exception {
    Application application = applicationService.getApplicationEntity(applicationId);
    assertEmployer(application, employerId);

    ApplicationNote applicationNote = ApplicationNote.builder()
      .application(application)
      .addedByUserId(employerId)
      .content(request.getContent())
      .build();

    ApplicationNote saved = applicationNoteRepository.save(applicationNote);
    return ApplicationMapper.toNoteResponse(saved);
  }

  @Override
  public List<ApplicationNoteResponse> getNotesByApplication(Long applicationId, Long employerId) throws Exception {
    return applicationNoteRepository.findByApplicationId(applicationId)
      .stream().map(ApplicationMapper::toNoteResponse).toList();
  }

  @Override
  public void deleteNote(Long applicationId, Long noteId, Long employerId) throws Exception {
    Application application = applicationService.getApplicationEntity(applicationId);
    assertEmployer(application, employerId);

    ApplicationNote note = applicationNoteRepository.findById(noteId)
      .orElseThrow(() -> new Exception("Note does not belong to this application"));

    applicationNoteRepository.delete(note);
  }

  private void assertEmployer(Application application, Long employerId) {
    if(!application.getEmployerId().equals(employerId)) {
      throw new RuntimeException("You're not authorized to update this application");
    }
  }
}
