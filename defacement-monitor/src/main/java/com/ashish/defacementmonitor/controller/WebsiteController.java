package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.HashCheckerService;
import com.ashish.defacementmonitor.service.WebsiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/websites")
public class WebsiteController {

    @Autowired
    private WebsiteService websiteService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HashCheckerService hashCheckerService;

    private User currentUser(Authentication auth) {
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping
    public List<Website> getAllWebsites(Authentication auth) {
        return websiteService.getWebsitesForUser(currentUser(auth));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getWebsiteById(@PathVariable Long id, Authentication auth) {
        Website website = websiteService.getWebsiteById(id);
        if (website == null || !website.getOwner().getId().equals(currentUser(auth).getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Website not found"));
        }
        return ResponseEntity.ok(website);
    }

    @PostMapping
    public ResponseEntity<?> createWebsite(@RequestBody Website website, Authentication auth) {
        User user = currentUser(auth);

        if (website.getName() == null || website.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Website name is required"));
        }
        if (website.getUrl() == null || website.getUrl().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Website URL is required"));
        }

        String rawUrl = website.getUrl().trim();
        if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) {
            rawUrl = "https://" + rawUrl;
        }

        // Check if user is already monitoring this specific URL
        List<Website> userWebsites = websiteService.getWebsitesForUser(user);
        final String finalUrl = rawUrl;
        boolean duplicate = userWebsites.stream().anyMatch(w -> w.getUrl().equalsIgnoreCase(finalUrl));
        if (duplicate) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "You are already monitoring this URL"));
        }

        website.setName(website.getName().trim());
        website.setUrl(rawUrl);
        website.setOwner(user);
        website.setActive(true);

        // Pre-compute baseline hash immediately if website is accessible
        try {
            String content = hashCheckerService.fetchWebsiteContent(rawUrl);
            if (content != null && !content.isEmpty()) {
                website.setBaselineHash(hashCheckerService.generateHash(content));
            }
        } catch (Exception e) {
            System.out.println("Initial hash fetch deferred to scheduler for: " + rawUrl + " (" + e.getMessage() + ")");
        }

        Website saved = websiteService.saveWebsite(website);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateWebsite(@PathVariable Long id, @RequestBody Website website, Authentication auth) {
        Website existing = websiteService.getWebsiteById(id);
        if (existing == null || !existing.getOwner().getId().equals(currentUser(auth).getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Website not found"));
        }
        existing.setName(website.getName() != null ? website.getName().trim() : existing.getName());
        existing.setActive(website.isActive());
        return ResponseEntity.ok(websiteService.saveWebsite(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWebsite(@PathVariable Long id, Authentication auth) {
        Website existing = websiteService.getWebsiteById(id);
        if (existing == null || !existing.getOwner().getId().equals(currentUser(auth).getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Website not found"));
        }
        websiteService.deleteWebsite(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Website removed from monitoring"));
    }
}