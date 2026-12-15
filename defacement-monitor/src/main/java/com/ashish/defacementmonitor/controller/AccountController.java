package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.WebsiteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final UserRepository userRepository;
    private final WebsiteService websiteService;

    public AccountController(UserRepository userRepository, WebsiteService websiteService) {
        this.userRepository = userRepository;
        this.websiteService = websiteService;
    }

    @PostMapping("/delete")
    @Transactional
    public ResponseEntity<?> deleteAccount(Authentication auth, HttpServletRequest request) {
        if (auth == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("admin".equalsIgnoreCase(user.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("error", "The shared demo admin account cannot be deleted."));
        }

        List<Website> userSites = websiteService.getWebsitesForUser(user);
        for (Website site : userSites) {
            websiteService.deleteWebsite(site.getId());
        }

        userRepository.delete(user);

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(Map.of("success", true, "message", "Account deleted successfully"));
    }
}
