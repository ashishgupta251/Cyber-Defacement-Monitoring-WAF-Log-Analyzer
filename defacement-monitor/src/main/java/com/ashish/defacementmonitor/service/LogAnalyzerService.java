package com.ashish.defacementmonitor.service;

import com.ashish.defacementmonitor.entity.AttackLog;
import com.ashish.defacementmonitor.repository.AttackLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LogAnalyzerService {

    @Autowired
    private AttackLogRepository attackLogRepository;


    private static final Pattern LOG_PATTERN = Pattern.compile(
            "^(\\S+) \\S+ \\S+ \\[(.+?)\\] \"(.+?)\" (\\d+) (\\d+)"
    );

    // Suspicious patterns
    private static final Pattern SQLI_PATTERN = Pattern.compile(
            "(?i)(union\\s+select|or\\s+1=1|drop\\s+table|--\\s|;\\s*shutdown|'\\s*or\\s*'1'\\s*=\\s*'1)"
    );

    private static final Pattern XSS_PATTERN = Pattern.compile(
            "(?i)(<script|javascript:|onerror\\s*=|onload\\s*=|<iframe)"
    );

    public void analyzeLine(String logLine) {
        Matcher matcher = LOG_PATTERN.matcher(logLine);

        if (!matcher.find()) {
            return;
        }

        String ip = matcher.group(1);
        String requestLine = matcher.group(3);

        String attackType = detectAttackType(requestLine);

        if (attackType != null) {
            String severity = calculateSeverity(attackType);

            AttackLog log = new AttackLog();
            log.setSourceIp(ip);
            log.setRequestLine(requestLine);
            log.setAttackType(attackType);
            log.setSeverity(severity);
            log.setRawLog(logLine);

            attackLogRepository.save(log);

            System.out.println("🚨 " + severity + " - " + attackType + " detected from IP: " + ip);
        }
    }

    private String detectAttackType(String requestLine) {
        if (SQLI_PATTERN.matcher(requestLine).find()) {
            return "SQL Injection";
        }
        if (XSS_PATTERN.matcher(requestLine).find()) {
            return "XSS";
        }
        return null;
    }

    private String calculateSeverity(String attackType) {
        return switch (attackType) {
            case "SQL Injection" -> "Critical";
            case "XSS" -> "High";
            default -> "Low";
        };
    }
}