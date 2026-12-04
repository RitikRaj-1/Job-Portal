package com.ritik.job.controller;

import com.ritik.job.service.EmailNotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {

  private final EmailNotificationService emailNotificationService;

  public NotificationController(EmailNotificationService emailNotificationService) {
    this.emailNotificationService = emailNotificationService;
  }

  @GetMapping("/send")
  public String sendEmail(@RequestParam(value = "to", required = false) String to) {
    if (to == null || to.isBlank()) {
      return "Application emails are sent from Kafka events. Pass ?to=email to send a manual test.";
    }
    emailNotificationService.sendManualTest(to);
    return "Email sent";
  }
}
