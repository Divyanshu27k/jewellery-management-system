package com.jewellery.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username:mock_email}")
    private String fromEmail;

    public EmailService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    public void sendPasswordResetEmail(String toEmail, String resetLink) {
        // Simple check to see if we are using the default mock email or a real one.
        // If it's still 'your_email@gmail.com' we just log it to avoid application
        // crashes.
        if ("your_email@gmail.com".equals(fromEmail) || "mock_email".equals(fromEmail)) {
            System.out.println("=========================================================");
            System.out.println("MOCK EMAIL SERVICE: Send to: " + toEmail);
            System.out.println("RESET LINK: " + resetLink);
            System.out.println("=========================================================");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Password Reset Request");
        message.setText("To reset your password, click the link below:\n\n" + resetLink
                + "\n\nThis link will expire in 15 minutes.\n\nIf you did not request a password reset, please ignore this email.");

        try {
            javaMailSender.send(message);
            System.out.println("Password reset email sent to " + toEmail);
        } catch (Exception e) {
            System.err.println("Failed to send email to " + toEmail + ": " + e.getMessage());
            // Optionally, we could throw an exception here depending on requirements
        }
    }
}
