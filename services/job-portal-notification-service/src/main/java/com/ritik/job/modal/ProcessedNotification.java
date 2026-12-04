package com.ritik.job.modal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "processed_notifications")
public class ProcessedNotification {

  @Id
  @Column(nullable = false, length = 120)
  private String eventId;

  @Column(nullable = false)
  private LocalDateTime processedAt;

  protected ProcessedNotification() {
  }

  public ProcessedNotification(String eventId, LocalDateTime processedAt) {
    this.eventId = eventId;
    this.processedAt = processedAt;
  }

  public String getEventId() {
    return eventId;
  }
}
