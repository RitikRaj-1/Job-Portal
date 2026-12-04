package com.ritik.job.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SearchEnhanceRequest {

  @NotBlank(message = "Query if required to search jobs")
  private String query;
}
