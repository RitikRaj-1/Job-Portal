package com.ritik.job.event;

import com.ritik.job.client.company.CompanyClient;
import com.ritik.job.client.job.JobClient;
import com.ritik.job.client.user.UserClient;
import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.modal.Application;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationEventPublisherTest {

  @Mock
  private KafkaTemplate<String, Object> kafkaTemplate;
  @Mock
  private UserClient userClient;
  @Mock
  private JobClient jobClient;
  @Mock
  private CompanyClient companyClient;

  private ApplicationEventPublisher publisher;

  @BeforeEach
  void setUp() {
    publisher = new ApplicationEventPublisher(kafkaTemplate, userClient, jobClient, companyClient);
  }

  @Test
  void statusChangeCarriesCandidateJobAndCompanyDetails() {
    when(userClient.getById(4L)).thenReturn(UserResponse.builder().id(4L).fullName("Ada").email("ada@example.com").build());
    when(jobClient.getById(9L)).thenReturn(JobResponse.builder().id(9L).title("Engineer").build());
    when(companyClient.getById(8L)).thenReturn(CompanyResponse.builder().id(8L).name("Acme").build());

    publisher.publishStatusChanged(application(), ApplicationStatus.PENDING, ApplicationStatus.REVIEWING, "Looks good");

    ArgumentCaptor<ApplicationStatusChangedEvent> event = ArgumentCaptor.forClass(ApplicationStatusChangedEvent.class);
    verify(kafkaTemplate).send(org.mockito.ArgumentMatchers.eq(ApplicationTopics.STATUS_CHANGED), org.mockito.ArgumentMatchers.eq("15"), event.capture());
    assertEquals("ada@example.com", event.getValue().getCandidateEmail());
    assertEquals("Ada", event.getValue().getCandidateName());
    assertEquals("Engineer", event.getValue().getJobTitle());
    assertEquals("Acme", event.getValue().getCompanyName());
    assertEquals(ApplicationStatus.REVIEWING, event.getValue().getNewStatus());
  }

  @Test
  void aDownstreamFailureDoesNotEscapeThePublisher() {
    when(userClient.getById(4L)).thenThrow(new RuntimeException("user service down"));

    assertDoesNotThrow(() ->
      publisher.publishSubmitted(application()));
  }

  private Application application() {
    return Application.builder()
      .id(15L)
      .candidateId(4L)
      .jobId(9L)
      .companyId(8L)
      .employerId(6L)
      .resumeId(3L)
      .status(ApplicationStatus.PENDING)
      .build();
  }
}
