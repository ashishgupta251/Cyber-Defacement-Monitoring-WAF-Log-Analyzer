package com.ashish.defacementmonitor.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "websites")
@Data
public class Website {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String url;

    @Column(name = "baseline_hash")
    private String baselineHash;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "created_at")
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "owner_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User owner;
}
