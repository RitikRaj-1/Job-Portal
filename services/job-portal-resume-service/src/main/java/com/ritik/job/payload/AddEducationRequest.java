package com.ritik.job.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddEducationRequest {

  @NotBlank(message = "Institution Name in required")
  private String institutionName;

  @NotBlank(message = "Degree is required")
  private String degree;

  private String fieldOfStudy;

  private String grade;

  @NotNull(message = "Start date is required")
  private LocalDate startDate;

  private LocalDate endDate;

  @Builder.Default
  private Boolean isCurrentlyStudying = false;

  private String description;

  private Integer displayOrder;
}
