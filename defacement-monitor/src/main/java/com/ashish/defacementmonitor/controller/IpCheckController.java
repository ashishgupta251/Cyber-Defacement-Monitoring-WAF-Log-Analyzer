package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.service.IpReputationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class IpCheckController {

    @Autowired
    private IpReputationService ipReputationService;

    @GetMapping("/api/ip-check/{ip}")
    public Map<String, Object> checkIp(@PathVariable String ip) {
        return ipReputationService.checkIp(ip);
    }
}
