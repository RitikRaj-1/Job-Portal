package com.ritik.job.payload;

import com.ritik.job.domain.ApplicationStatus;
import lombok.Data;

@Data
public class UpdateApplicationStatusRequest {

  private ApplicationStatus status;
}
