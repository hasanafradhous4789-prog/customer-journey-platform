package com.lexitech.customerjourney.repository;

import com.lexitech.customerjourney.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findByCurrentStageId(Long stageId);
}