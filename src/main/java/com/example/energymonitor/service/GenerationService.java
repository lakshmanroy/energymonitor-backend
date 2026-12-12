package com.example.energymonitor.service;

import com.example.energymonitor.dto.GenerationRequest;
import com.example.energymonitor.dto.GenerationResponse;
import com.example.energymonitor.exception.ResourceNotFoundException;
import com.example.energymonitor.model.GenerationRecord;
import com.example.energymonitor.model.Plant;
import com.example.energymonitor.repository.GenerationRecordRepository;
import com.example.energymonitor.repository.PlantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenerationService {

    private final GenerationRecordRepository recordRepository;
    private final PlantRepository plantRepository;

    public GenerationService(GenerationRecordRepository recordRepository, PlantRepository plantRepository) {
        this.recordRepository = recordRepository;
        this.plantRepository = plantRepository;
    }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public GenerationResponse add(GenerationRequest request) {
        Plant plant = plantRepository.findById(request.plantId())
                .orElseThrow(() -> new ResourceNotFoundException("Plant not found with id " + request.plantId()));

        if (recordRepository.existsByPlantIdAndRecordDate(request.plantId(), request.recordDate())) {
            throw new IllegalArgumentException(
                    "A record already exists for this plant on " + request.recordDate());
        }

        GenerationRecord record = new GenerationRecord();
        record.setPlant(plant);
        record.setRecordDate(request.recordDate());
        record.setActualMwh(request.actualMwh());
        record.setForecastMwh(request.forecastMwh());
        return toResponse(recordRepository.save(record));
    }

    public List<GenerationResponse> getAll() {
        return recordRepository.findAllByOrderByRecordDateDescIdDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<GenerationResponse> getByPlant(Long plantId) {
        return recordRepository.findByPlantIdOrderByRecordDateDesc(plantId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<GenerationResponse> getAlerts() {
        return getAll().stream()
                .filter(GenerationResponse::alert)
                .toList();
    }

    public void delete(Long id) {
        if (!recordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Record not found with id " + id);
        }
        recordRepository.deleteById(id);
    }

    // Deviation and threshold-alert logic
    public GenerationResponse toResponse(GenerationRecord r) {
        double deviationMwh = r.getActualMwh() - r.getForecastMwh();
        double deviationPercent = r.getForecastMwh() == 0
                ? 0.0
                : (deviationMwh / r.getForecastMwh()) * 100.0;
        boolean alert = Math.abs(deviationPercent) > r.getPlant().getAlertThresholdPercent();

        return new GenerationResponse(
                r.getId(),
                r.getPlant().getId(),
                r.getPlant().getName(),
                r.getPlant().getType(),
                r.getRecordDate(),
                r.getActualMwh(),
                r.getForecastMwh(),
                round2(deviationMwh),
                round2(deviationPercent),
                alert
        );
    }
}