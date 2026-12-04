package com.ritik.job.service;

import com.ritik.job.event.ApplicationStatusChangedEvent;
import com.ritik.job.event.ApplicationSubmittedEvent;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

  private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

  private final JavaMailSender mailSender;

  @Value("${spring.mail.username:}")
  private String fromEmail;

  public EmailNotificationService(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  public void sendStatusChanged(ApplicationStatusChangedEvent event) {
    if (event.getCandidateEmail() == null || event.getCandidateEmail().isBlank()) {
      log.warn("No candidate email for application {}. Status email was not sent.", event.getApplicationId());
      return;
    }
    String subject = "Application update: " + text(event.getNewStatus() != null ? event.getNewStatus().name() : null, "updated");
    String body = """
      <h1>Your application status changed</h1>
      <p>Hello %s,</p>
      <p>Your application for <strong>%s</strong> at <strong>%s</strong> moved from %s to <strong>%s</strong>.</p>
      %s
      """.formatted(
      escape(text(event.getCandidateName(), "there")),
      escape(text(event.getJobTitle(), "a role")),
      escape(text(event.getCompanyName(), "the company")),
      escape(text(event.getOldStatus() != null ? event.getOldStatus().name() : null, "the previous status")),
      escape(text(event.getNewStatus() != null ? event.getNewStatus().name() : null, "a new status")),
      event.getNote() == null || event.getNote().isBlank()
        ? ""
        : "<p>Note: " + escape(event.getNote()) + "</p>"
    );
    sendEmail(event.getCandidateEmail(), subject, body);
  }

  public void sendSubmitted(ApplicationSubmittedEvent event) {
    if (event.getCandidateEmail() != null && !event.getCandidateEmail().isBlank()) {
      sendEmail(
        event.getCandidateEmail(),
        "Application received for " + text(event.getJobTitle(), "a role"),
        """
          <h1>Application received</h1>
          <p>Hello %s,</p>
          <p>Your application for <strong>%s</strong> at <strong>%s</strong> has been submitted.</p>
          """.formatted(
          escape(text(event.getCandidateName(), "there")),
          escape(text(event.getJobTitle(), "a role")),
          escape(text(event.getCompanyName(), "the company"))
        )
      );
    } else {
      log.warn("No candidate email for application {}. Confirmation was not sent.", event.getApplicationId());
    }

    if (event.getCompanyEmail() != null && !event.getCompanyEmail().isBlank()) {
      sendEmail(
        event.getCompanyEmail(),
        "New application for " + text(event.getJobTitle(), "a role"),
        """
          <h1>New application</h1>
          <p>%s applied for <strong>%s</strong>.</p>
          """.formatted(
          escape(text(event.getCandidateName(), "A candidate")),
          escape(text(event.getJobTitle(), "a role"))
        )
      );
    }
  }

  public void sendManualTest(String recipient) {
    sendEmail(recipient, "Job portal notification test", "<p>This is a manual notification test.</p>");
  }

  private void sendEmail(String recipient, String subject, String body) {
    try {
      MimeMessage mimeMessage = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
      if (fromEmail != null && !fromEmail.isBlank()) {
        helper.setFrom(fromEmail);
      }
      helper.setTo(recipient);
      helper.setSubject(subject);
      helper.setText(body, true);
      mailSender.send(mimeMessage);
      log.info("Email sent to {}", recipient);
    } catch (MailException | MessagingException exception) {
      throw new IllegalStateException("Failed to send email to " + recipient, exception);
    }
  }

  private String text(String value, String fallback) {
    return value == null || value.isBlank() ? fallback : value;
  }

  private String escape(String value) {
    return value
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;");
  }
}
