package com.ritik.job.service;


import com.ritik.job.dto.response.ApplicationNoteResponse;
import com.ritik.job.payload.AddApplicationNoteRequest;

import java.util.List;

public interface ApplicationNoteService {

  ApplicationNoteResponse addNote(Long applicationId, Long employerId, AddApplicationNoteRequest request) throws Exception;

  List<ApplicationNoteResponse> getNotesByApplication(Long applicationId, Long employerId) throws Exception;

  void deleteNote(Long applicationId, Long noteId, Long employerId) throws Exception;
}
