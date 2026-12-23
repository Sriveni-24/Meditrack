package com.meditrack.controller;

import com.meditrack.entity.User;
import com.meditrack.service.EmailService;
import com.meditrack.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Random;

@Controller
public class PasswordResetController {

    private final UserService userService;
    private final EmailService emailService;

    public PasswordResetController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String sendResetOtp(@RequestParam("email") String email,
                               HttpSession session,
                               Model model) {
        try {
            User user = userService.findByEmail(email);
            if (user == null) {
                model.addAttribute("error", "No account found with that email.");
                return "forgot-password";
            }

            String otp = String.format("%06d", new Random().nextInt(999999));
            session.setAttribute("resetEmail", email);
            session.setAttribute("resetOtp", otp);
            session.setAttribute("otpExpiry", System.currentTimeMillis() + (10 * 60 * 1000)); // 10 min

            emailService.sendPasswordResetOtp(email, otp);
            return "redirect:/reset-password";
        } catch (Exception e) {
            model.addAttribute("error", "Could not send email. Please check your mail settings.");
            return "forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage() {
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam("otp") String otp,
                                @RequestParam("newPassword") String newPassword,
                                HttpSession session,
                                Model model) {
        String sessionOtp = (String) session.getAttribute("resetOtp");
        String email = (String) session.getAttribute("resetEmail");
        Long expiry = (Long) session.getAttribute("otpExpiry");

        if (sessionOtp == null || email == null || expiry == null || System.currentTimeMillis() > expiry) {
            model.addAttribute("error", "OTP expired. Please request a new code.");
            return "forgot-password";
        }

        if (!sessionOtp.equals(otp.trim())) {
            model.addAttribute("error", "Invalid OTP. Please try again.");
            return "reset-password";
        }

        userService.updatePassword(email, newPassword);
        session.removeAttribute("resetOtp");
        session.removeAttribute("resetEmail");
        session.removeAttribute("otpExpiry");

        return "redirect:/login?resetSuccess";
    }
}