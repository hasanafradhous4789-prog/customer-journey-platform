package com.lexitech.customerjourney.controller;

import com.lexitech.customerjourney.entity.JourneyStage;
import com.lexitech.customerjourney.service.JourneyStageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stages")
public class JourneyStageController {

    private final JourneyStageService journeyStageService;

    public JourneyStageController(JourneyStageService journeyStageService) {
        this.journeyStageService = journeyStageService;
    }

    @PostMapping
    public ResponseEntity<JourneyStage> createStage(@RequestBody JourneyStage stage) {
        JourneyStage createdStage = journeyStageService.createStage(stage);
        return new ResponseEntity<>(createdStage, HttpStatus.CREATED);
    }

    @GetMapping
    public List<JourneyStage> getAllStages() {
        return journeyStageService.getAllStages();
    }

    @PutMapping("/{id}")
    public JourneyStage updateStage(
            @PathVariable Long id,
            @RequestBody JourneyStage stage) {
        return journeyStageService.updateStage(id, stage);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStage(@PathVariable Long id) {
        journeyStageService.deleteStage(id);
        return ResponseEntity.noContent().build();
    }
}