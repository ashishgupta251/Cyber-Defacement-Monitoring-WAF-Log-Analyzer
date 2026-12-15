package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Controller
public class SignupController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    // Min 8 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special character
    private static final Pattern PASSWORD_POLICY = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$"
    );

    public SignupController(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("openPanel", "signup");
        return "landing";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String username,
                         @RequestParam String email,
                         @RequestParam String password,
                         @RequestParam String confirmPassword,
                         HttpSession session,
                         Model model) {

        String cleanUsername = username != null ? username.trim() : "";
        String cleanEmail = email != null ? email.trim() : "";

        model.addAttribute("username", cleanUsername);
        model.addAttribute("email", cleanEmail);
        model.addAttribute("openPanel", "signup");

        if (userRepository.findByUsername(cleanUsername).isPresent()) {
            model.addAttribute("error", "Username already taken.");
            return "landing";
        }
        if (userRepository.findByEmailIgnoreCase(cleanEmail).isPresent()) {
            model.addAttribute("error", "Email already registered.");
            return "landing";
        }
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "landing";
        }
        if (!PASSWORD_POLICY.matcher(password).matches()) {
            model.addAttribute("error", "Password must be at least 8 characters and include an uppercase letter, a lowercase letter, a number, and a special character.");
            return "landing";
        }

        // Generate 6-digit OTP code
        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));

        // Store registration info in session pending OTP verification
        session.setAttribute("PENDING_USERNAME", cleanUsername);
        session.setAttribute("PENDING_EMAIL", cleanEmail);
        session.setAttribute("PENDING_PASSWORD_HASH", passwordEncoder.encode(password));
        session.setAttribute("PENDING_OTP", otp);
        session.setAttribute("PENDING_OTP_EXPIRY", LocalDateTime.now().plusMinutes(5));

        // Send customized branded HTML email with OTP
        emailService.sendSignupOtpEmail(cleanEmail, cleanUsername, otp);

        model.addAttribute("openPanel", "otp");
        model.addAttribute("otpEmail", cleanEmail);
        model.addAttribute("infoMessage", "A 6-digit verification code has been sent to " + cleanEmail);

        return "landing";
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session, Model model) {
        String pendingEmail = (String) session.getAttribute("PENDING_EMAIL");
        if (pendingEmail == null) {
            return "redirect:/?signup";
        }
        model.addAttribute("openPanel", "otp");
        model.addAttribute("otpEmail", pendingEmail);
        return "landing";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String otp, HttpSession session, Model model) {
        String pendingUsername = (String) session.getAttribute("PENDING_USERNAME");
        String pendingEmail = (String) session.getAttribute("PENDING_EMAIL");
        String pendingPasswordHash = (String) session.getAttribute("PENDING_PASSWORD_HASH");
        String expectedOtp = (String) session.getAttribute("PENDING_OTP");
        LocalDateTime expiry = (LocalDateTime) session.getAttribute("PENDING_OTP_EXPIRY");

        if (pendingUsername == null || pendingEmail == null || expectedOtp == null || expiry == null) {
            model.addAttribute("error", "Session expired or invalid. Please sign up again.");
            model.addAttribute("openPanel", "signup");
            return "landing";
        }

        if (LocalDateTime.now().isAfter(expiry)) {
            model.addAttribute("error", "Verification code has expired. Please click 'Resend OTP'.");
            model.addAttribute("openPanel", "otp");
            model.addAttribute("otpEmail", pendingEmail);
            return "landing";
        }

        String submittedOtp = otp != null ? otp.trim() : "";
        if (!expectedOtp.equals(submittedOtp)) {
            model.addAttribute("error", "Invalid verification code. Please check your email.");
            model.addAttribute("openPanel", "otp");
            model.addAttribute("otpEmail", pendingEmail);
            return "landing";
        }

        // Final check before creation
        if (userRepository.findByUsername(pendingUsername).isPresent() || userRepository.findByEmailIgnoreCase(pendingEmail).isPresent()) {
            model.addAttribute("error", "An account with these details was already activated.");
            model.addAttribute("openPanel", "login");
            return "landing";
        }

        // Create and save verified user
        User user = new User();
        user.setUsername(pendingUsername);
        user.setEmail(pendingEmail);
        user.setPassword(pendingPasswordHash);
        user.setRole("USER");
        userRepository.save(user);

        // Clear session
        session.removeAttribute("PENDING_USERNAME");
        session.removeAttribute("PENDING_EMAIL");
        session.removeAttribute("PENDING_PASSWORD_HASH");
        session.removeAttribute("PENDING_OTP");
        session.removeAttribute("PENDING_OTP_EXPIRY");

        return "redirect:/login?registered";
    }

    @PostMapping("/resend-otp")
    public String resendOtp(HttpSession session, Model model) {
        String pendingUsername = (String) session.getAttribute("PENDING_USERNAME");
        String pendingEmail = (String) session.getAttribute("PENDING_EMAIL");

        if (pendingUsername == null || pendingEmail == null) {
            model.addAttribute("error", "No pending registration found. Please sign up.");
            model.addAttribute("openPanel", "signup");
            return "landing";
        }

        String newOtp = String.format("%06d", secureRandom.nextInt(1_000_000));
        session.setAttribute("PENDING_OTP", newOtp);
        session.setAttribute("PENDING_OTP_EXPIRY", LocalDateTime.now().plusMinutes(5));

        emailService.sendSignupOtpEmail(pendingEmail, pendingUsername, newOtp);

        model.addAttribute("openPanel", "otp");
        model.addAttribute("otpEmail", pendingEmail);
        model.addAttribute("infoMessage", "A new 6-digit verification code has been sent.");
        return "landing";
    }
}
