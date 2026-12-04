package com.ritik.job.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationNoteResponse {

  private Long id;
  private Long addedByUserId;
  private String content;
  private LocalDateTime createdAt;
}
