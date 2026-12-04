package com.ritik.job.event;

import com.ritik.job.client.company.CompanyClient;
import com.ritik.job.client.job.JobClient;
import com.ritik.job.client.user.UserClient;
import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.dto.response.CompanyResponse;
import com.ritik.job.dto.response.JobResponse;
import com.ritik.job.dto.response.UserResponse;
import com.ritik.job.modal.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class ApplicationEventPublisher {

  public static final String topic = ApplicationTopics.STATUS_CHANGED;

  public static final String submittedTopic = ApplicationTopics.SUBMITTED;

  private static final Logger log = LoggerFactory.getLogger(ApplicationEventPublisher.class);

  private final KafkaTemplate<String, Object> kafkaTemplate;

  private final UserClient userClient;

  private final JobClient jobClient;

  private final CompanyClient companyClient;

  public ApplicationEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                                   UserClient userClient,
                                   JobClient jobClient,
                                   CompanyClient companyClient) {
    this.kafkaTemplate = kafkaTemplate;
    this.userClient = userClient;
    this.jobClient = jobClient;
    this.companyClient = companyClient;
  }

  public void publishSubmitted(Application app) {
    try {
      UserResponse candidate = userClient.getById(app.getCandidateId());
      JobResponse job = jobClient.getById(app.getJobId());
      CompanyResponse company = companyClient.getById(app.getCompanyId());
      ApplicationSubmittedEvent event = ApplicationSubmittedEvent.builder()
        .eventId(UUID.randomUUID().toString())
        .applicationId(app.getId())
        .candidateId(app.getCandidateId())
        .candidateEmail(candidate != null ? candidate.getEmail() : null)
        .candidateName(candidate != null ? candidate.getFullName() : null)
        .jobTitle(job != null ? job.getTitle() : null)
        .companyName(company != null ? company.getName() : null)
        .companyEmail(company != null ? company.getEmail() : null)
        .submittedAt(LocalDateTime.now())
        .build();
      send(submittedTopic, app.getId(), event);
    } catch (RuntimeException exception) {
      log.error("Failed to publish application submitted event for {}", app.getId(), exception);
    }
  }

  public void publishStatusChanged(Application app,
                                   ApplicationStatus oldStatus,
                                   ApplicationStatus newStatus,
                                   String note) {
    if (oldStatus == newStatus) {
      return;
    }
    try {
      UserResponse candidate = userClient.getById(app.getCandidateId());
      JobResponse job = jobClient.getById(app.getJobId());
      CompanyResponse company = companyClient.getById(app.getCompanyId());
      ApplicationStatusChangedEvent event = ApplicationStatusChangedEvent.builder()
        .eventId(UUID.randomUUID().toString())
        .applicationId(app.getId())
        .candidateId(app.getCandidateId())
        .candidateEmail(candidate != null ? candidate.getEmail() : null)
        .candidateName(candidate != null ? candidate.getFullName() : null)
        .oldStatus(oldStatus)
        .newStatus(newStatus)
        .note(note)
        .jobTitle(job != null ? job.getTitle() : null)
        .companyName(company != null ? company.getName() : null)
        .changedAt(LocalDateTime.now())
        .build();
      send(topic, app.getId(), event);
    } catch (RuntimeException exception) {
      log.error("Failed to publish application status event for {}", app.getId(), exception);
    }
  }

  private void send(String topicName, Long applicationId, Object event) {
    CompletableFuture<SendResult<String, Object>> future =
      kafkaTemplate.send(topicName, String.valueOf(applicationId), event);
    if (future != null) {
      future.whenComplete((result, exception) -> {
        if (exception != null) {
          log.error("Kafka send failed for topic {} and application {}", topicName, applicationId, exception);
        }
      });
    }
  }
}
