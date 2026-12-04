package com.ritik.job.service;

import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.event.ApplicationStatusChangedEvent;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.Properties;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class NotificationDeliveryServiceTest {

  @Autowired
  private NotificationDeliveryService notificationDeliveryService;

  @MockitoBean
  private JavaMailSender mailSender;

  @BeforeEach
  void setUp() {
    when(mailSender.createMimeMessage()).thenAnswer(invocation ->
      new MimeMessage(Session.getInstance(new Properties())));
  }

  @Test
  void theSameEventIsEmailedOnce() {
    ApplicationStatusChangedEvent event = ApplicationStatusChangedEvent.builder()
      .eventId("evt-1")
      .applicationId(15L)
      .candidateEmail("ada@example.com")
      .candidateName("Ada")
      .jobTitle("Engineer")
      .companyName("Acme")
      .oldStatus(ApplicationStatus.PENDING)
      .newStatus(ApplicationStatus.REVIEWING)
      .changedAt(LocalDateTime.parse("2026-12-04T09:00:00"))
      .build();

    notificationDeliveryService.deliverStatusChanged(event);
    notificationDeliveryService.deliverStatusChanged(event);

    verify(mailSender, times(1)).send(any(MimeMessage.class));
  }
}
