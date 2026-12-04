package com.ritik.job.service.impl;

import com.ritik.job.domain.AIShortListStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApplicationScreeningServiceTest {

  @Test
  void scoreBandsMatchTheShortlistStatuses() {
    assertEquals(AIShortListStatus.AUTO_SHORTLISTED, ApplicationScreeningService.fromScore(80));
    assertEquals(AIShortListStatus.REVIEW_RECOMMENDED, ApplicationScreeningService.fromScore(60));
    assertEquals(AIShortListStatus.PENDING_REVIEW, ApplicationScreeningService.fromScore(40));
    assertEquals(AIShortListStatus.LOW_MATCH, ApplicationScreeningService.fromScore(39));
  }
}
