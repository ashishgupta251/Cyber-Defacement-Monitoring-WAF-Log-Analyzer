package com.ashish.defacementmonitor.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "defacement_alerts")
@Data
public class DefacementAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "website_id", nullable = false)
    private Long websiteId;

    @Column(name = "website_url", nullable = false)
    private String websiteUrl;

    @Column(name = "old_hash")
    private String oldHash;

    @Column(name = "new_hash")
    private String newHash;

    @Column(name = "detected_at")
    private LocalDateTime detectedAt = LocalDateTime.now();

    @Column(name = "resolved")
    private boolean resolved = false;
}
