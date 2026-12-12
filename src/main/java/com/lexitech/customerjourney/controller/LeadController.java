package com.lexitech.customerjourney.controller;

import com.lexitech.customerjourney.entity.Lead;
import com.lexitech.customerjourney.service.LeadService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping
    public ResponseEntity<Lead> createLead(
            @Valid @RequestBody Lead lead) {
        return new ResponseEntity<>(
                leadService.createLead(lead),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Lead>> getAllLeads() {
        return ResponseEntity.ok(
                leadService.getAllLeads());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lead> getLeadById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                leadService.getLeadById(id));
    }

    @GetMapping("/stage/{stageId}")
    public ResponseEntity<List<Lead>> getLeadsByStage(
            @PathVariable Long stageId) {
        return ResponseEntity.ok(
                leadService.getLeadsByStage(stageId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Lead> updateLead(
            @PathVariable Long id,
            @Valid @RequestBody Lead lead) {
        return ResponseEntity.ok(
                leadService.updateLead(id, lead));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLead(
            @PathVariable Long id) {
        leadService.deleteLead(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{leadId}/stage/{stageId}")
    public ResponseEntity<Lead> assignStage(
            @PathVariable Long leadId,
            @PathVariable Long stageId) {
        return ResponseEntity.ok(
                leadService.assignStage(leadId, stageId));
    }
}