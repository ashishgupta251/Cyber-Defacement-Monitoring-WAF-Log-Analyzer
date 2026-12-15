package com.ashish.defacementmonitor.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class IpReputationService {

    @Value("${abuseipdb.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> checkIp(String ip) {
        try {
            String url = "https://api.abuseipdb.com/api/v2/check?ipAddress=" + ip + "&maxAgeInDays=90";

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("Key", apiKey);
            headers.set("Accept", "application/json");

            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);

            org.springframework.http.ResponseEntity<Map> response = restTemplate.exchange(
                    url, org.springframework.http.HttpMethod.GET, entity, Map.class);

            Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");

            Map<String, Object> result = new HashMap<>();
            result.put("ip", ip);
            result.put("abuseConfidenceScore", data.get("abuseConfidenceScore"));
            result.put("totalReports", data.get("totalReports"));
            result.put("countryCode", data.get("countryCode"));
            result.put("isp", data.get("isp"));

            return result;
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("ip", ip);
            error.put("error", "Could not check IP: " + e.getMessage());
            return error;
        }
    }
}
