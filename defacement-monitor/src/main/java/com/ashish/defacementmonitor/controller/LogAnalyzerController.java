package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.entity.AttackLog;
import com.ashish.defacementmonitor.repository.AttackLogRepository;
import com.ashish.defacementmonitor.service.LogAnalyzerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
public class LogAnalyzerController {

    @Autowired
    private LogAnalyzerService logAnalyzerService;

    @Autowired
    private AttackLogRepository attackLogRepository;

    // Ek single log line bhejo test karne ke liye
    @PostMapping("/analyze")
    public String analyzeLog(@RequestBody String logLine) {
        logAnalyzerService.analyzeLine(logLine);
        return "Log analyzed";
    }

    // Saare detected attacks dekhne ke liye
    @GetMapping("/attacks")
    public List<AttackLog> getAllAttacks() {
        return attackLogRepository.findAll();
    }
}