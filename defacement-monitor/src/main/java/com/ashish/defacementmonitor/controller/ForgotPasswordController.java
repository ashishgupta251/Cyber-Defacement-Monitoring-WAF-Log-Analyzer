package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Controller
public class ForgotPasswordController {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.base-url:http://localhost:8080}")
    private String configuredBaseUrl;

    public ForgotPasswordController(UserRepository userRepository, EmailService emailService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    private String resolveBaseUrl(HttpServletRequest request) {
        if (configuredBaseUrl != null && !configuredBaseUrl.isBlank() && !configuredBaseUrl.contains("localhost")) {
            return configuredBaseUrl.replaceAll("/+$", "");
        }
        if (request != null) {
            String proto = request.getHeader("X-Forwarded-Proto");
            if (proto == null || proto.isBlank()) {
                proto = request.getScheme();
            }
            String host = request.getHeader("X-Forwarded-Host");
            if (host == null || host.isBlank()) {
                host = request.getHeader("Host");
            }
            if (host != null && !host.isBlank()) {
                return (proto + "://" + host).replaceAll("/+$", "");
            }
        }
        return configuredBaseUrl != null ? configuredBaseUrl.replaceAll("/+$", "") : "http://localhost:8080";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String sendResetLink(@RequestParam String email, HttpServletRequest request, Model model) {
        String cleanEmail = email != null ? email.trim() : "";
        var userOpt = userRepository.findByEmailIgnoreCase(cleanEmail);

        // Security best practice: same message to prevent email enumeration
        model.addAttribute("message", "If that email is registered, a password reset link has been sent.");

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // Secure single-use UUID reset token
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            // 10 minutes expiry
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(10));
            userRepository.save(user);

            String baseUrl = resolveBaseUrl(request);
            String resetLink = baseUrl + "/reset-password?token=" + token;

            // Send branded HTML email with direct 1-click Reset Link
            emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), resetLink);
        }

        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam(required = false) String token, Model model) {
        if (token == null || token.isBlank()) {
            model.addAttribute("error", "Invalid password reset request. Please use the link sent to your email.");
            return "reset-password";
        }

        var userOpt = userRepository.findByResetToken(token.trim());
        if (userOpt.isEmpty() || userOpt.get().getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "reset-password";
        }

        model.addAttribute("token", token.trim());
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token, @RequestParam String password, Model model) {
        String cleanToken = token != null ? token.trim() : "";
        var userOpt = userRepository.findByResetToken(cleanToken);

        if (userOpt.isEmpty() || userOpt.get().getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            model.addAttribute("error", "This reset link is invalid or has expired.");
            return "reset-password";
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(password));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        return "redirect:/login?reset";
    }
}
