package com.ritik.job.service;

import com.ritik.job.event.ApplicationStatusChangedEvent;
import com.ritik.job.event.ApplicationSubmittedEvent;
import com.ritik.job.modal.ProcessedNotification;
import com.ritik.job.repository.ProcessedNotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

@Service
public class NotificationDeliveryService {

  private static final Logger log = LoggerFactory.getLogger(NotificationDeliveryService.class);

  private final ProcessedNotificationRepository processedNotificationRepository;

  private final EmailNotificationService emailNotificationService;

  private final TransactionTemplate transactionTemplate;

  public NotificationDeliveryService(ProcessedNotificationRepository processedNotificationRepository,
                                     EmailNotificationService emailNotificationService,
                                     PlatformTransactionManager transactionManager) {
    this.processedNotificationRepository = processedNotificationRepository;
    this.emailNotificationService = emailNotificationService;
    this.transactionTemplate = new TransactionTemplate(transactionManager);
  }

  public void deliverStatusChanged(ApplicationStatusChangedEvent event) {
    String eventId = event.getEventId();
    if (eventId == null || eventId.isBlank()) {
      eventId = "status:" + event.getApplicationId() + ":" + event.getNewStatus() + ":" + event.getChangedAt();
    }
    deliver(eventId, () -> emailNotificationService.sendStatusChanged(event));
  }

  public void deliverSubmitted(ApplicationSubmittedEvent event) {
    String eventId = event.getEventId();
    if (eventId == null || eventId.isBlank()) {
      eventId = "submitted:" + event.getApplicationId() + ":" + event.getSubmittedAt();
    }
    deliver(eventId, () -> emailNotificationService.sendSubmitted(event));
  }

  private void deliver(String eventId, Runnable send) {
    if (!claim(eventId)) {
      log.info("Skipping duplicate notification {}", eventId);
      return;
    }
    try {
      send.run();
    } catch (RuntimeException exception) {
      release(eventId);
      throw exception;
    }
  }

  private boolean claim(String eventId) {
    try {
      Boolean claimed = transactionTemplate.execute(status -> {
        if (processedNotificationRepository.existsById(eventId)) {
          return false;
        }
        processedNotificationRepository.save(new ProcessedNotification(eventId, LocalDateTime.now()));
        return true;
      });
      return Boolean.TRUE.equals(claimed);
    } catch (DataIntegrityViolationException exception) {
      return false;
    }
  }

  private void release(String eventId) {
    transactionTemplate.executeWithoutResult(status -> processedNotificationRepository.deleteById(eventId));
  }
}
