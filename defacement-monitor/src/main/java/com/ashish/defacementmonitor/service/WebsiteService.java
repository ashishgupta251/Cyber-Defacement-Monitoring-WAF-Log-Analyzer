package com.ashish.defacementmonitor.service;

import com.ashish.defacementmonitor.entity.User;
import com.ashish.defacementmonitor.entity.Website;
import com.ashish.defacementmonitor.repository.WebsiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WebsiteService {

    @Autowired
    private WebsiteRepository websiteRepository;

    // Scheduler ke liye — SAARI websites (sab users ki), monitoring global rehta hai
    public List<Website> getAllWebsites() {
        return websiteRepository.findAll();
    }

    // Dashboard/API ke liye — sirf ek specific user ki websites
    public List<Website> getWebsitesForUser(User owner) {
        return websiteRepository.findByOwner(owner);
    }

    public Website getWebsiteById(Long id) {
        return websiteRepository.findById(id).orElse(null);
    }

    public Website saveWebsite(Website website) {
        return websiteRepository.save(website);
    }

    public void deleteWebsite(Long id) {
        websiteRepository.deleteById(id);
    }
}