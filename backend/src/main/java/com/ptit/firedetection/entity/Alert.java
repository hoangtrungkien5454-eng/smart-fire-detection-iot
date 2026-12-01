package com.ptit.firedetection.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "alert")
@Data
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "alert_id")
    private Long alertId;

    @Column(nullable = false)
    private String type; // FIRE_ALARM_CRITICAL, TEMP_HIGH, GAS_LEAK, DEVICE_OFFLINE, POWER_FAULT, SENSOR_FAULT

    @Column(nullable = false)
    private String severity; // CRITICAL, HIGH, MEDIUM

    @Column(nullable = false)
    private String status; // OPEN, ACKNOWLEDGED, RESOLVED

    @Column(name = "device_id")
    private String deviceId;

    @Column(name = "room_id")
    private String roomId;

    private Double value;
    private Double threshold;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "acknowledged_by")
    private String acknowledgedBy;

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;
}
