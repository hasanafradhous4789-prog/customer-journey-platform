package com.lexitech.customerjourney.controller;

import com.lexitech.customerjourney.entity.AuditLog;
import com.lexitech.customerjourney.entity.JourneyWorkflow;
import com.lexitech.customerjourney.service.OrchestrationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orchestration")
public class OrchestrationController {

    private final OrchestrationService service;

    public OrchestrationController(OrchestrationService service) {
        this.service = service;
    }

    @PostMapping("/events")
    public Map<String, String> publishEvent(@RequestBody Map<String, Object> event) {
        return Map.of("result", service.processEvent(event));
    }

    @PostMapping("/events/async")
    public Map<String, String> enqueueEvent(@RequestBody Map<String, Object> event) {
        return Map.of("status", service.enqueueEvent(event));
    }

    @PutMapping("/workflows/{leadId}/{state}")
    public JourneyWorkflow controlWorkflow(@PathVariable Long leadId, @PathVariable String state) {
        return service.updateState(leadId, state.toUpperCase());
    }

    @GetMapping("/workflows")
    public List<JourneyWorkflow> workflows() {
        return service.getAllWorkflows();
    }

    @GetMapping("/audit-logs")
    public List<AuditLog> auditLogs() {
        return service.getAllAuditLogs();
    }

    @GetMapping("/config")
    public Map<String, String> getConfig() {
        return Map.of("defaultRule", service.getDefaultRule());
    }

    @PutMapping("/config")
    public Map<String, String> updateConfig(@RequestBody Map<String, String> body) {
        service.setDefaultRule(body.getOrDefault("defaultRule", "HIGH_PRIORITY_AI_CALL"));
        return Map.of("defaultRule", service.getDefaultRule());
    }
}