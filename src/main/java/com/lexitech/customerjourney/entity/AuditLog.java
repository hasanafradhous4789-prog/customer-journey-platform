package com.lexitech.customerjourney.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String idempotencyKey;

    private Long leadId;
    private String eventType;
    private String actionTaken;
    private String detail;
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuditLog() {}

    public AuditLog(String idempotencyKey, Long leadId, String eventType, String actionTaken, String detail) {
        this.idempotencyKey = idempotencyKey;
        this.leadId = leadId;
        this.eventType = eventType;
        this.actionTaken = actionTaken;
        this.detail = detail;
    }

    public Long getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Long getLeadId() { return leadId; }
    public String getEventType() { return eventType; }
    public String getActionTaken() { return actionTaken; }
    public String getDetail() { return detail; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}