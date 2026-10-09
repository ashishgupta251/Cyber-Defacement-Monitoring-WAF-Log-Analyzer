package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.WebsiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/websites")
public class WebsiteController {

    @Autowired
    private WebsiteService websiteService;

    @Autowired
    private UserRepository userRepository;

    private User currentUser(Authentication auth) {
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping
    public List<Website> getAllWebsites(Authentication auth) {
        return websiteService.getWebsitesForUser(currentUser(auth));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Website> getWebsiteById(@PathVariable Long id, Authentication auth) {
        Website website = websiteService.getWebsiteById(id);
        if (website == null || !website.getOwner().getId().equals(currentUser(auth).getId())) {
            return ResponseEntity.status(404).build();
        }
        return ResponseEntity.ok(website);
    }

    @PostMapping
    public Website createWebsite(@RequestBody Website website, Authentication auth) {
        website.setOwner(currentUser(auth));
        return websiteService.saveWebsite(website);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Website> updateWebsite(@PathVariable Long id, @RequestBody Website website, Authentication auth) {
        Website existing = websiteService.getWebsiteById(id);
        if (existing == null || !existing.getOwner().getId().equals(currentUser(auth).getId())) {
            return ResponseEntity.status(404).build();
        }
        website.setId(id);
        website.setOwner(existing.getOwner());
        return ResponseEntity.ok(websiteService.saveWebsite(website));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWebsite(@PathVariable Long id, Authentication auth) {
        Website existing = websiteService.getWebsiteById(id);
        if (existing == null || !existing.getOwner().getId().equals(currentUser(auth).getId())) {
            return ResponseEntity.status(404).build();
        }
        websiteService.deleteWebsite(id);
        return ResponseEntity.ok().build();
    }
}