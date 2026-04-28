package com.careerpath.backend.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

@Service
public class EmailService {

    private static final Logger log = Logger.getLogger(EmailService.class.getName());
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpEmail(String to, String otp, String purpose) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("CareerPath - Your OTP Code");
            message.setText("Hello,\n\nYour OTP for " + purpose + " is: " + otp +
                    "\n\nThis code expires in 5 minutes.\n\nIf you did not request this, please ignore this email.\n\n— CareerPath Team");
            mailSender.send(message);
            log.info("OTP email sent to " + to);
        } catch (Exception e) {
            log.warning("Failed to send OTP email to " + to + ": " + e.getMessage());
        }
    }

    public void sendWelcomeEmail(String to, String studentName, String mentorName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("CareerPath - Welcome! You've been assigned a mentor");
            message.setText("Hello " + studentName + ",\n\nGreat news! " + mentorName +
                    " has been assigned as your career mentor on CareerPath.\n\n" +
                    "Your mentor will be sending you daily tasks and guidance to help you on your career journey.\n\n" +
                    "Log in to your CareerPath account to get started!\n\nBest regards,\nThe CareerPath Team");
            mailSender.send(message);
            log.info("Welcome email sent to " + to);
        } catch (Exception e) {
            log.warning("Failed to send welcome email to " + to + ": " + e.getMessage());
        }
    }

    public void sendTaskNotificationEmail(String to, String studentName, String taskTitle, String taskDescription) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("CareerPath - New Task: " + taskTitle);
            message.setText("Hello " + studentName + ",\n\nYour mentor has assigned a new task:\n\n" +
                    taskTitle + "\n\n" + taskDescription +
                    "\n\nLog in to CareerPath to view details.\n\n— CareerPath Team");
            mailSender.send(message);
            log.info("Task notification email sent to " + to);
        } catch (Exception e) {
            log.warning("Failed to send task email to " + to + ": " + e.getMessage());
        }
    }

    public void sendPasswordResetConfirmation(String to) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("CareerPath - Password Reset Successful");
            message.setText("Hello,\n\nYour password has been reset successfully.\n\n— CareerPath Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.warning("Failed to send password reset confirmation to " + to + ": " + e.getMessage());
        }
    }
}
