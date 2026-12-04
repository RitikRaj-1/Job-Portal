package com.ritik.job.repository;

import com.ritik.job.modal.ProcessedNotification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedNotificationRepository extends JpaRepository<ProcessedNotification, String> {
}
