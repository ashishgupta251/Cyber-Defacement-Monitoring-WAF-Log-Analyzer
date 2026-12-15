package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.AttackLogRepository;
import com.ashish.defacementmonitor.repository.DefacementAlertRepository;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.WebsiteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    private final WebsiteService websiteService;
    private final DefacementAlertRepository alertRepository;
    private final AttackLogRepository attackLogRepository;
    private final UserRepository userRepository;

    public DashboardController(WebsiteService websiteService,
                               DefacementAlertRepository alertRepository,
                               AttackLogRepository attackLogRepository,
                               UserRepository userRepository) {
        this.websiteService = websiteService;
        this.alertRepository = alertRepository;
        this.attackLogRepository = attackLogRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        User currentUser = userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Website> websites = websiteService.getWebsitesForUser(currentUser);
        List<Long> websiteIds = websites.stream().map(Website::getId).collect(Collectors.toList());

        var alerts = websiteIds.isEmpty() ? List.<com.ashish.defacementmonitor.entity.DefacementAlert>of()
                : alertRepository.findByWebsiteIdIn(websiteIds);
        
        // Non-admin users without websites start with a clean slate (no dummy logs)
        var attacks = (websiteIds.isEmpty() && !"admin".equalsIgnoreCase(currentUser.getUsername()))
                ? List.<com.ashish.defacementmonitor.entity.AttackLog>of()
                : attackLogRepository.findAll();

        long openAlerts = alerts.stream().filter(a -> !a.isResolved()).count();
        long criticalAttacks = attacks.stream().filter(a -> "Critical".equals(a.getSeverity())).count();

        model.addAttribute("websites", websites);
        model.addAttribute("totalWebsites", websites.size());

        model.addAttribute("alerts", alerts);
        model.addAttribute("totalAlerts", alerts.size());
        model.addAttribute("openAlerts", openAlerts);

        model.addAttribute("attacks", attacks);
        model.addAttribute("totalAttacks", attacks.size());
        model.addAttribute("criticalAttacks", criticalAttacks);

        return "dashboard";
    }
}