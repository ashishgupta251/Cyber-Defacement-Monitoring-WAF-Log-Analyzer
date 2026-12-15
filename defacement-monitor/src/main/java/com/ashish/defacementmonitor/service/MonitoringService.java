package com.ashish.defacementmonitor.service;

import com.ashish.defacementmonitor.entity.DefacementAlert;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.DefacementAlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MonitoringService {

    @Autowired
    private WebsiteService websiteService;

    @Autowired
    private HashCheckerService hashCheckerService;

    @Autowired
    private DefacementAlertRepository alertRepository;

    @Autowired
    private EmailService emailService;

    @Scheduled(fixedRateString = "${app.scan.interval}")
    public void monitorAllWebsites() {
        List<Website> websites = websiteService.getAllWebsites();
        System.out.println("Scheduler running... checking " + websites.size() + " websites");

        for (Website website : websites) {
            checkWebsite(website);
        }
    }

    @Async
    public void checkWebsite(Website website) {
        try {
            String currentContent = hashCheckerService.fetchWebsiteContent(website.getUrl());
            String currentHash = hashCheckerService.generateHash(currentContent);

            if (website.getBaselineHash() == null) {
                website.setBaselineHash(currentHash);
                websiteService.saveWebsite(website);
                System.out.println("Baseline set for: " + website.getUrl());
            } else if (!website.getBaselineHash().equals(currentHash)) {
                DefacementAlert alert = new DefacementAlert();
                alert.setWebsiteId(website.getId());
                alert.setWebsiteUrl(website.getUrl());
                alert.setOldHash(website.getBaselineHash());
                alert.setNewHash(currentHash);
                alertRepository.save(alert);

                System.out.println("⚠️ DEFACEMENT DETECTED: " + website.getUrl());

                String subject = "🚨 Defacement Alert: " + website.getUrl();
                String body = "Website: " + website.getUrl() + "\n" +
                        "Old Hash: " + alert.getOldHash() + "\n" +
                        "New Hash: " + alert.getNewHash() + "\n" +
                        "Detected At: " + alert.getDetectedAt();
                emailService.sendAlertEmail(subject, body);

                website.setBaselineHash(currentHash);
                websiteService.saveWebsite(website);
            } else {
                System.out.println("No change: " + website.getUrl());
            }
        } catch (Exception e) {
            System.out.println("Error checking " + website.getUrl() + ": " + e.getMessage());
        }
    }
}
