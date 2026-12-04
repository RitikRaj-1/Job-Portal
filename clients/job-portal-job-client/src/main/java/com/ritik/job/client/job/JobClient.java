package com.ritik.job.client.job;

import com.ritik.job.dto.response.JobResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "job-portal-job-service")
public interface JobClient {

  @GetMapping("/api/jobs/{id}")
  JobResponse getById(@PathVariable("id") Long id);
}
