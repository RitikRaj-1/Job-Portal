package com.ritik.job.listener;

import com.ritik.job.domain.ApplicationStatus;
import com.ritik.job.event.ApplicationStatusChangedEvent;
import com.ritik.job.event.ApplicationTopics;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = {
  "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
  "spring.kafka.listener.auto-startup=true",
  "spring.kafka.consumer.auto-offset-reset=earliest",
  "spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer",
  "spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JacksonJsonDeserializer",
  "spring.kafka.consumer.properties.spring.json.trusted.packages=com.ritik.job.event",
  "spring.kafka.consumer.properties.spring.json.use.type.headers=true",
  "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
  "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JacksonJsonSerializer",
  "spring.kafka.producer.properties.spring.json.add.type.headers=true"
})
@EmbeddedKafka(partitions = 1, topics = {ApplicationTopics.STATUS_CHANGED, ApplicationTopics.SUBMITTED})
class ApplicationNotificationListenerTest {

  @Autowired
  private KafkaTemplate<String, Object> kafkaTemplate;

  @MockitoBean
  private JavaMailSender mailSender;

  @BeforeEach
  void setUp() {
    when(mailSender.createMimeMessage()).thenAnswer(invocation ->
      new MimeMessage(Session.getInstance(new Properties())));
  }

  @Test
  void aPublishedStatusEventIsConsumedAndEmailed() {
    ApplicationStatusChangedEvent event = ApplicationStatusChangedEvent.builder()
      .eventId("evt-kafka-1")
      .applicationId(15L)
      .candidateEmail("ada@example.com")
      .candidateName("Ada")
      .jobTitle("Engineer")
      .companyName("Acme")
      .oldStatus(ApplicationStatus.PENDING)
      .newStatus(ApplicationStatus.SHORTLISTED)
      .changedAt(LocalDateTime.parse("2026-12-04T09:30:00"))
      .build();

    kafkaTemplate.send(ApplicationTopics.STATUS_CHANGED, "15", event);

    await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
      verify(mailSender, atLeastOnce()).send(any(MimeMessage.class)));
  }
}
