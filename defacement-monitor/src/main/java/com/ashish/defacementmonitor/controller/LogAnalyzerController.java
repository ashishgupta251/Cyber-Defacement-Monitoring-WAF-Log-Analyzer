package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.AttackLog;
import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.AttackLogRepository;
import com.ashish.defacementmonitor.repository.UserRepository;
import com.ashish.defacementmonitor.service.LogAnalyzerService;
import com.ashish.defacementmonitor.service.WebsiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogAnalyzerController {

    @Autowired
    private LogAnalyzerService logAnalyzerService;

    @Autowired
    private AttackLogRepository attackLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WebsiteService websiteService;

    // Ek single log line bhejo test karne ke liye
    @PostMapping("/analyze")
    public String analyzeLog(@RequestBody String logLine) {
        logAnalyzerService.analyzeLine(logLine);
        return "Log analyzed";
    }

    // Saare detected attacks dekhne ke liye
    @GetMapping("/attacks")
    public List<AttackLog> getAllAttacks(Authentication auth) {
        if (auth != null) {
            User user = userRepository.findByUsername(auth.getName()).orElse(null);
            if (user != null && !"admin".equalsIgnoreCase(user.getUsername())) {
                List<Website> sites = websiteService.getWebsitesForUser(user);
                if (sites.isEmpty()) {
                    return List.of();
                }
            }
        }
        return attackLogRepository.findAll();
    }
}