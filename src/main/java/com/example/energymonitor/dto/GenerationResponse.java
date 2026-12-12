package com.example.energymonitor.dto;

import com.example.energymonitor.model.EnergyType;

import java.time.LocalDate;

public record GenerationResponse(
        Long id,
        Long plantId,
        String plantName,
        EnergyType type,
        LocalDate recordDate,
        double actualMwh,
        double forecastMwh,
        double deviationMwh,
        double deviationPercent,
        boolean alert
) {
}