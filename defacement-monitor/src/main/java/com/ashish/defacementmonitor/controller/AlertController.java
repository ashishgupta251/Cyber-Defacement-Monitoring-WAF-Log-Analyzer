package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.DefacementAlert;
import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.DefacementAlertRepository;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.WebsiteService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final DefacementAlertRepository alertRepository;
    private final UserRepository userRepository;
    private final WebsiteService websiteService;

    public AlertController(DefacementAlertRepository alertRepository,
                           UserRepository userRepository,
                           WebsiteService websiteService) {
        this.alertRepository = alertRepository;
        this.userRepository = userRepository;
        this.websiteService = websiteService;
    }

    @GetMapping
    public List<DefacementAlert> getMyAlerts(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Long> siteIds = websiteService.getWebsitesForUser(user).stream()
                .map(Website::getId)
                .collect(Collectors.toList());
        if (siteIds.isEmpty()) {
            return List.of();
        }
        return alertRepository.findByWebsiteIdIn(siteIds);
    }
}
