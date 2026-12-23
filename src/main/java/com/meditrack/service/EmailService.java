package com.meditrack.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetOtp(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("MediTrack - Password Reset OTP");
        message.setText("Your password reset code is: " + otp
                + "\n\nThis code is valid for 10 minutes. If you did not request a reset, ignore this email.");
        mailSender.send(message);
    }
}