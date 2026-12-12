package com.example.energymonitor.controller;

import com.example.energymonitor.dto.GenerationRequest;
import com.example.energymonitor.dto.GenerationResponse;
import com.example.energymonitor.service.GenerationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class GenerationController {

    private final GenerationService generationService;

    public GenerationController(GenerationService generationService) {
        this.generationService = generationService;
    }

    @GetMapping
    public List<GenerationResponse> getAll(@RequestParam(required = false) Long plantId) {
        if (plantId != null) {
            return generationService.getByPlant(plantId);
        }
        return generationService.getAll();
    }

    @GetMapping("/alerts")
    public List<GenerationResponse> getAlerts() {
        return generationService.getAlerts();
    }

    @PostMapping
    public ResponseEntity<GenerationResponse> add(@Valid @RequestBody GenerationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(generationService.add(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        generationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}