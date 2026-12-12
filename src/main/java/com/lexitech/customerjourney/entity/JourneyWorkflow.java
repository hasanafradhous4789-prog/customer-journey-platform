package com.lexitech.customerjourney.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "journey_workflows")
public class JourneyWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long leadId;
    private String ruleName;
    private String state = "RUNNING";
    private String currentStep = "LEAD_CAPTURED";
    private boolean voiceCallInProgress = false;
    private String assignedSalesRep;
    private int retryCount = 0;
    private long lastEventEpoch = 0L;
    private LocalDateTime nextReminderAt;
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLeadId() { return leadId; }
    public void setLeadId(Long leadId) { this.leadId = leadId; }
    public String getRuleName() { return ruleName; }
    public void setRuleName(String ruleName) { this.ruleName = ruleName; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCurrentStep() { return currentStep; }
    public void setCurrentStep(String currentStep) { this.currentStep = currentStep; }
    public boolean isVoiceCallInProgress() { return voiceCallInProgress; }
    public void setVoiceCallInProgress(boolean voiceCallInProgress) { this.voiceCallInProgress = voiceCallInProgress; }
    public String getAssignedSalesRep() { return assignedSalesRep; }
    public void setAssignedSalesRep(String assignedSalesRep) { this.assignedSalesRep = assignedSalesRep; }
    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
    public long getLastEventEpoch() { return lastEventEpoch; }
    public void setLastEventEpoch(long lastEventEpoch) { this.lastEventEpoch = lastEventEpoch; }
    public LocalDateTime getNextReminderAt() { return nextReminderAt; }
    public void setNextReminderAt(LocalDateTime nextReminderAt) { this.nextReminderAt = nextReminderAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}