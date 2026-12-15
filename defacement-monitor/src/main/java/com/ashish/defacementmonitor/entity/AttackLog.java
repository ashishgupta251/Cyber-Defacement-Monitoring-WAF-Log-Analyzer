package com.ashish.defacementmonitor.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "attack_logs")
@Data
public class AttackLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_ip")
    private String sourceIp;

    @Column(name = "request_line", length = 1000)
    private String requestLine;

    @Column(name = "attack_type")
    private String attackType;

    @Column(name = "severity")
    private String severity;

    @Column(name = "raw_log", length = 2000)
    private String rawLog;

    @Column(name = "detected_at")
    private LocalDateTime detectedAt = LocalDateTime.now();
}
