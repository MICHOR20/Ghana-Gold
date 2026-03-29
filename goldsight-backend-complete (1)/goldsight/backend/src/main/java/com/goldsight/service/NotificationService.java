package com.goldsight.service;

import com.goldsight.model.AnomalyAlert;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * NotificationService — Dispatches alerts and system notifications.
 *
 * MVP: Logs notifications.
 * Production: Integrate with email (Spring Mail), SMS (Twilio),
 *             or push notifications (Firebase) as needed.
 */
@Service
@Slf4j
public class NotificationService {

    @Async
    public void sendAlertNotification(AnomalyAlert alert) {
        log.warn(
            "[ALERT] {} severity anomaly detected in {} — type: {}, confidence: {}%",
            alert.getSeverity(),
            alert.getRegionName(),
            alert.getAnomalyType(),
            Math.round(alert.getConfidenceScore() * 100)
        );
        // Production:
        // emailService.send(governmentAgentEmails, buildAlertEmail(alert));
        // smsService.send(emergencyContacts, buildAlertSms(alert));
        // webSocketService.broadcastAlert(AnomalyAlertResponse.from(alert));
    }

    @Async
    public void sendWelcomeEmail(String email, String firstName) {
        log.info("[EMAIL] Welcome email queued for: {} ({})", email, firstName);
        // Production: emailService.sendTemplate("welcome", email, Map.of("name", firstName));
    }

    @Async
    public void sendPasswordResetEmail(String email, String resetToken) {
        log.info("[EMAIL] Password reset email queued for: {}", email);
        // Production: emailService.sendTemplate("password-reset", email, Map.of("token", resetToken));
    }
}
