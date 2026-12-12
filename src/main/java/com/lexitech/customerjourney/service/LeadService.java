package com.lexitech.customerjourney.service;

import com.lexitech.customerjourney.entity.JourneyStage;
import com.lexitech.customerjourney.entity.Lead;
import com.lexitech.customerjourney.repository.JourneyStageRepository;
import com.lexitech.customerjourney.repository.LeadRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeadService {

    private final LeadRepository leadRepository;
    private final JourneyStageRepository journeyStageRepository;

    public LeadService(LeadRepository leadRepository, JourneyStageRepository journeyStageRepository) {
        this.leadRepository = leadRepository;
        this.journeyStageRepository = journeyStageRepository;
    }

    public Lead createLead(Lead lead) {
        if (lead.getStatus() == null || lead.getStatus().isBlank()) {
            lead.setStatus("NEW");
        }
        return leadRepository.save(lead);
    }

    public List<Lead> getAllLeads() {
        return leadRepository.findAll();
    }

    public Lead getLeadById(Long id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found: " + id));
    }

    public List<Lead> getLeadsByStage(Long stageId) {
        return leadRepository.findByCurrentStageId(stageId);
    }

    public Lead updateLead(Long id, Lead updatedLead) {
        Lead existing = getLeadById(id);
        existing.setName(updatedLead.getName());
        existing.setEmail(updatedLead.getEmail());
        existing.setPhone(updatedLead.getPhone());
        if (updatedLead.getStatus() != null) {
            existing.setStatus(updatedLead.getStatus());
        }
        return leadRepository.save(existing);
    }

    public void deleteLead(Long id) {
        leadRepository.deleteById(id);
    }

    public Lead assignStage(Long leadId, Long stageId) {
        Lead lead = getLeadById(leadId);
        JourneyStage stage = journeyStageRepository.findById(stageId)
                .orElseThrow(() -> new RuntimeException("Stage not found: " + stageId));
        lead.setCurrentStage(stage);
        return leadRepository.save(lead);
    }
}