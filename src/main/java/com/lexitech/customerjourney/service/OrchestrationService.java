package com.lexitech.customerjourney.service;

import com.lexitech.customerjourney.entity.AuditLog;
import com.lexitech.customerjourney.entity.JourneyWorkflow;
import com.lexitech.customerjourney.repository.AuditLogRepository;
import com.lexitech.customerjourney.repository.JourneyWorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

@Service
public class OrchestrationService {

    private final JourneyWorkflowRepository workflowRepo;
    private final AuditLogRepository auditRepo;

    private final BlockingQueue<Map<String, Object>> eventQueue =
            new LinkedBlockingQueue<>();

    private final ConcurrentHashMap<Long, Object> leadLocks =
            new ConcurrentHashMap<>();

    private volatile String defaultRule = "HIGH_PRIORITY_AI_CALL";

    public OrchestrationService(JourneyWorkflowRepository workflowRepo,
                                AuditLogRepository auditRepo) {
        this.workflowRepo = workflowRepo;
        this.auditRepo = auditRepo;
    }

    public String enqueueEvent(Map<String, Object> event) {
        if (event == null || event.get("leadId") == null
                || event.get("eventType") == null) {
            throw new IllegalArgumentException(
                    "leadId and eventType are required");
        }

        return eventQueue.offer(event) ? "QUEUED" : "QUEUE_FAILED";
    }

    @Transactional
    public String processEvent(Map<String, Object> event) {

        if (event == null || event.get("leadId") == null
                || event.get("eventType") == null) {
            throw new IllegalArgumentException(
                    "leadId and eventType are required");
        }

        Long leadId;
        try {
            leadId = Long.valueOf(String.valueOf(event.get("leadId")));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid leadId");
        }

        String eventType = String.valueOf(event.get("eventType"));
        String outcome = String.valueOf(
                event.getOrDefault("outcome", ""));

        String key = String.valueOf(event.getOrDefault(
                "idempotencyKey",
                leadId + "-" + eventType + "-" + outcome));

        long eventEpoch;
        try {
            eventEpoch = Long.parseLong(String.valueOf(
                    event.getOrDefault(
                            "eventEpoch", System.currentTimeMillis())));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid eventEpoch");
        }

        Object lock = leadLocks.computeIfAbsent(
                leadId, k -> new Object());

        synchronized (lock) {

            if (auditRepo.existsByIdempotencyKey(key)) {
                return "DUPLICATE_IGNORED";
            }

            JourneyWorkflow wf = workflowRepo.findByLeadId(leadId)
                    .orElseGet(() -> {
                        JourneyWorkflow created = new JourneyWorkflow();
                        created.setLeadId(leadId);
                        created.setRuleName(defaultRule);
                        created.setRetryCount(0);
                        created.setLastEventEpoch(0L);
                        created.setVoiceCallInProgress(false);
                        return workflowRepo.save(created);
                    });

            if ("PAUSED".equals(wf.getState())
                    || "CANCELLED".equals(wf.getState())) {
                auditRepo.save(new AuditLog(
                        key, leadId, eventType,
                        "SKIPPED_" + wf.getState(),
                        "Workflow is not active"));
                return "SKIPPED_" + wf.getState();
            }

            long lastEpoch = wf.getLastEventEpoch();

            if (eventEpoch < lastEpoch) {
                auditRepo.save(new AuditLog(
                        key, leadId, eventType,
                        "OUT_OF_ORDER_IGNORED",
                        "Older event received"));
                return "OUT_OF_ORDER_IGNORED";
            }

            wf.setLastEventEpoch(eventEpoch);

            int retries = wf.getRetryCount();

            String action;

            if ("LEAD_CREATED".equals(eventType)) {
                wf.setVoiceCallInProgress(true);
                wf.setCurrentStep("AI_VOICE_CALL_TRIGGERED");
                action = "TRIGGER_AI_VOICE_CALL";

            } else if ("WHATSAPP_REPLY".equals(eventType)
                    && wf.isVoiceCallInProgress()) {

                wf.setVoiceCallInProgress(false);
                wf.setCurrentStep("WHATSAPP_REPLY_RECEIVED");
                wf.setAssignedSalesRep("SalesRep-A");
                action = "STOP_CALL_AND_ROUTE_TO_SALES";

            } else if ("CALL_OUTCOME".equals(eventType)
                    && "INTERESTED".equalsIgnoreCase(outcome)) {

                wf.setVoiceCallInProgress(false);
                wf.setCurrentStep("ROUTED_TO_SALES");
                wf.setAssignedSalesRep("SalesRep-A");
                action = "SEND_WHATSAPP_AND_ROUTE_SALES";

            } else if ("CALL_OUTCOME".equals(eventType)
                    && "NO_ANSWER".equalsIgnoreCase(outcome)) {

                wf.setVoiceCallInProgress(false);
                retries++;
                wf.setRetryCount(retries);

                if (retries <= 2) {
                    wf.setCurrentStep("RETRY_SCHEDULED");
                    action = "SCHEDULE_RETRY_" + retries;
                } else {
                    wf.setCurrentStep("WHATSAPP_FALLBACK");
                    action = "SEND_WHATSAPP_FOLLOWUP";
                }

                wf.setNextReminderAt(
                        LocalDateTime.now().plusHours(2));

            } else if ("INACTIVE_CHECK".equals(eventType)) {

                wf.setCurrentStep("REACTIVATION_STARTED");
                wf.setNextReminderAt(
                        LocalDateTime.now().plusDays(1));
                action = "INITIATE_REACTIVATION";

            } else {
                wf.setCurrentStep("UPDATED_" + eventType);
                action = "LOG_EVENT";
            }

            wf.setUpdatedAt(LocalDateTime.now());
            workflowRepo.save(wf);

            auditRepo.save(new AuditLog(
                    key,
                    leadId,
                    eventType,
                    action,
                    wf.getCurrentStep()));

            return action;
        }
    }

    public JourneyWorkflow updateState(Long leadId, String newState) {

        if ("RESUMED".equals(newState) || "ACTIVE".equals(newState)) {
            newState = "RUNNING";
        }

        if (!List.of("RUNNING", "PAUSED", "CANCELLED")
                .contains(newState)) {
            throw new IllegalArgumentException("Invalid workflow state");
        }

        JourneyWorkflow wf = workflowRepo.findByLeadId(leadId)
                .orElseThrow(() ->
                        new RuntimeException("Workflow not found"));

        wf.setState(newState);
        wf.setUpdatedAt(LocalDateTime.now());

        String key = leadId + "-STATE-" + newState
                + "-" + System.nanoTime();

        auditRepo.save(new AuditLog(
                key, leadId, "CONTROL",
                "STATE_" + newState, "Admin action"));

        return workflowRepo.save(wf);
    }

    public List<JourneyWorkflow> getAllWorkflows() {
        return workflowRepo.findAll();
    }

    public List<AuditLog> getAllAuditLogs() {
        return auditRepo.findAll();
    }

    public String getDefaultRule() {
        return defaultRule;
    }

    public void setDefaultRule(String rule) {
        if (rule == null || rule.isBlank()) {
            throw new IllegalArgumentException("Rule cannot be empty");
        }
        this.defaultRule = rule;
    }
}
