# Architecture & Sequence Diagrams

## Architecture
Website / Webhooks -> OrchestrationController -> LinkedBlockingQueue -> OrchestrationService (Per-Lead Lock + Idempotency + Out-of-Order Check) -> H2 JPA (Leads, JourneyStages, JourneyWorkflows, AuditLogs) <- Admin Dashboard (/index.html)

## Sequence (AI Voice Call + WhatsApp Conflict Resolution)
1. Lead -> OrchestrationService: LEAD_CREATED (idempotencyKey=L1-1)
2. OrchestrationService -> Workflow: TRIGGER_AI_VOICE_CALL (voiceCallInProgress=true)
3. Lead -> OrchestrationService: WHATSAPP_REPLY (while voiceCallInProgress=true)
4. OrchestrationService -> Workflow: PREEMPT_CALL_SUPPRESS_DUPLICATE_WA_ROUTE_SALES (SalesRep-A)

## 3 Complex Customer Journeys
1. Competing AI Voice Call + WhatsApp Reply: Call preempted, duplicate WhatsApp suppressed, lead routed to SalesRep-A.
2. No Answer Retry + WhatsApp Fallback: CALL_OUTCOME (NO_ANSWER) x3 triggers 2 scheduled retries then WHATSAPP_FALLBACK.
3. Inactive Reactivation + Pause/Resume: INACTIVE_CHECK starts REACTIVATION_STARTED, admin pauses (PAUSED) and resumes (RUNNING).
