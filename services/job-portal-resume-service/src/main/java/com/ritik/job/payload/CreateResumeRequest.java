package com.ritik.job.payload;

import com.ritik.job.domain.ResumeTemplate;
import com.ritik.job.domain.ResumeVisibility;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateResumeRequest {

  @NotBlank(message = "Resume title is required")
  private String title;

  private ResumeTemplate template;

  private ResumeVisibility visibility;

  private Boolean isDefault;
}
