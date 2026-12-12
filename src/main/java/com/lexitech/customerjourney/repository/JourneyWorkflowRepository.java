package com.lexitech.customerjourney.repository;

import com.lexitech.customerjourney.entity.JourneyWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JourneyWorkflowRepository extends JpaRepository<JourneyWorkflow, Long> {
    Optional<JourneyWorkflow> findByLeadId(Long leadId);
}