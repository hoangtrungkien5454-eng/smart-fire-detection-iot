package com.ptit.firedetection.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "device")
@Data
public class Device {
    @Id
    @Column(name = "device_id")
    private String deviceId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type; // SENSOR_NODE, ACTUATOR_NODE

    @Column(nullable = false)
    private String status; // REGISTERED, PROVISIONED, ACTIVE, OFFLINE, FAULT, LOCKED, DECOMMISSIONED

    @Column(nullable = false)
    private String mode; // AUTO, MANUAL

    @Column(name = "room_id")
    private String roomId;

    @Column(name = "fw_version")
    private String fwVersion;

    @Column(name = "last_seen_at")
    private Instant lastSeenAt;
}
