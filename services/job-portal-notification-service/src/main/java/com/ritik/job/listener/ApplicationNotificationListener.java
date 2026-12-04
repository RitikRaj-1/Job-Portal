package com.ritik.job.listener;

import com.ritik.job.event.ApplicationStatusChangedEvent;
import com.ritik.job.event.ApplicationSubmittedEvent;
import com.ritik.job.event.ApplicationTopics;
import com.ritik.job.service.NotificationDeliveryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class ApplicationNotificationListener {

  private final NotificationDeliveryService notificationDeliveryService;

  public ApplicationNotificationListener(NotificationDeliveryService notificationDeliveryService) {
    this.notificationDeliveryService = notificationDeliveryService;
  }

  @KafkaListener(topics = ApplicationTopics.STATUS_CHANGED, groupId = "job-portal-notification")
  public void onStatusChanged(ApplicationStatusChangedEvent event) {
    notificationDeliveryService.deliverStatusChanged(event);
  }

  @KafkaListener(topics = ApplicationTopics.SUBMITTED, groupId = "job-portal-notification")
  public void onSubmitted(ApplicationSubmittedEvent event) {
    notificationDeliveryService.deliverSubmitted(event);
  }
}
