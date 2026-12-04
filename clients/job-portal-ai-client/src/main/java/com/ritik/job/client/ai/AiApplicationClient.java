package com.ritik.job.client.ai;

import com.ritik.job.client.ai.dto.CoverLetterRequest;
import com.ritik.job.client.ai.dto.ScreeningScoreRequest;
import com.ritik.job.dto.response.AiTextResponse;
import com.ritik.job.dto.response.ScreeningScoreResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "job-portal-ai-service")
public interface AiApplicationClient {

  @PostMapping("/api/ai/application/cover-letter")
  AiTextResponse generateCoverLetter(@RequestBody CoverLetterRequest request);

  @PostMapping("/api/ai/application/screening-core")
  ScreeningScoreResponse scoreCandidate(@RequestBody ScreeningScoreRequest request);
}
