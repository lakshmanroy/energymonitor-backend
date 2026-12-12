package com.example.energymonitor.dto;

public record DashboardSummary(
        long totalPlants,
        long totalRecords,
        double totalActualMwh,
        double totalForecastMwh,
        double overallDeviationPercent,
        long alertCount
) {
}