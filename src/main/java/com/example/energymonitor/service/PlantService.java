package com.example.energymonitor.service;

import com.example.energymonitor.exception.ResourceNotFoundException;
import com.example.energymonitor.model.Plant;
import com.example.energymonitor.repository.PlantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlantService {

    private final PlantRepository plantRepository;

    public PlantService(PlantRepository plantRepository) {
        this.plantRepository = plantRepository;
    }

    public List<Plant> getAll() {
        return plantRepository.findAll();
    }

    public Plant getById(Long id) {
        return plantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plant not found with id " + id));
    }

    public Plant create(Plant plant) {
        plant.setId(null);
        return plantRepository.save(plant);
    }

    public Plant update(Long id, Plant data) {
        Plant plant = getById(id);
        plant.setName(data.getName());
        plant.setCommissioningDate(data.getCommissioningDate());
        plant.setLatitude(data.getLatitude());
        plant.setLongitude(data.getLongitude());
        plant.setType(data.getType());
        plant.setLocation(data.getLocation());
        plant.setCapacityMw(data.getCapacityMw());
        plant.setAlertThresholdPercent(data.getAlertThresholdPercent());
        return plantRepository.save(plant);
    }

    public void delete(Long id) {
        Plant plant = getById(id);
        plantRepository.delete(plant);
    }
}