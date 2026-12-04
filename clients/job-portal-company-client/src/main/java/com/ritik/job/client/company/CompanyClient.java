package com.ritik.job.client.company;

import com.ritik.job.dto.response.CompanyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "job-portal-company-service")
public interface CompanyClient {

  @GetMapping("/api/companies/{id}")
  CompanyResponse getById(@PathVariable("id") Long id);

  @GetMapping("/api/companies/my")
  CompanyResponse getMine(@RequestHeader("X-User-Id") Long ownerId);
}
