package com.ritik.job.controller;

import com.ritik.job.dto.response.ApiResponse;
import com.ritik.job.dto.response.ApplicationNoteResponse;
import com.ritik.job.payload.AddApplicationNoteRequest;
import com.ritik.job.service.ApplicationNoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications/{applicationId}/notes")
public class ApplicationNoteController {

  private final ApplicationNoteService noteService;

  public ApplicationNoteController(ApplicationNoteService applicationNoteService) {
    this.noteService = applicationNoteService;
  }

  @PostMapping("/add")
  public ResponseEntity<ApplicationNoteResponse> addNote(
    @PathVariable Long applicationId,
    @RequestHeader("X-User-Id") Long employerId,
    @RequestBody @Valid AddApplicationNoteRequest req
  ) throws Exception {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(noteService.addNote(applicationId, employerId, req));
  }

  @GetMapping
  public ResponseEntity<List<ApplicationNoteResponse>> getNotes(
    @PathVariable Long applicationId,
    @RequestHeader("X-User-Id") Long employerId) throws Exception {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(noteService.getNotesByApplication(applicationId, employerId));
  }

  @DeleteMapping("/{noteId}/delete")
  public ResponseEntity<ApiResponse> deleteNote(
    @PathVariable Long applicationId,
    @PathVariable Long noteId,
    @RequestHeader("X-User-Id") Long employerId
  ) throws Exception {
    noteService.deleteNote(applicationId, noteId, employerId);
    return ResponseEntity.ok(new ApiResponse(
      "Note deleted successfully",
      true
    ));
  }
}
