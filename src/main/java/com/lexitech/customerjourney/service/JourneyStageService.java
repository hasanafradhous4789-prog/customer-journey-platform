package com.lexitech.customerjourney.service;

import com.lexitech.customerjourney.entity.JourneyStage;
import com.lexitech.customerjourney.repository.JourneyStageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JourneyStageService {

    private final JourneyStageRepository journeyStageRepository;

    public JourneyStageService(JourneyStageRepository journeyStageRepository) {
        this.journeyStageRepository = journeyStageRepository;
    }

    public JourneyStage createStage(JourneyStage stage) {
        return journeyStageRepository.save(stage);
    }

    public List<JourneyStage> getAllStages() {
        return journeyStageRepository.findAll();
    }

    public JourneyStage updateStage(Long id, JourneyStage updatedStage) {
        JourneyStage existing = journeyStageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stage not found: " + id));

        existing.setStageName(updatedStage.getStageName());
        existing.setStageOrder(updatedStage.getStageOrder());
        existing.setDescription(updatedStage.getDescription());

        return journeyStageRepository.save(existing);
    }

    public void deleteStage(Long id) {
        journeyStageRepository.deleteById(id);
    }
}