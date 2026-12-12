package com.example.energymonitor.controller;

import com.example.energymonitor.model.Plant;
import com.example.energymonitor.service.PlantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/plants")
public class PlantController {

    private final PlantService plantService;

    public PlantController(PlantService plantService) {
        this.plantService = plantService;
    }

    @GetMapping
    public List<Plant> getAll() {
        return plantService.getAll();
    }

    @GetMapping("/{id}")
    public Plant getById(@PathVariable Long id) {
        return plantService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Plant> create(@Valid @RequestBody Plant plant) {
        return ResponseEntity.status(HttpStatus.CREATED).body(plantService.create(plant));
    }

    @PutMapping("/{id}")
    public Plant update(@PathVariable Long id, @Valid @RequestBody Plant plant) {
        return plantService.update(id, plant);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        plantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}