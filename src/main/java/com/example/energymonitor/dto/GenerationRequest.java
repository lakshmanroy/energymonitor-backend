package com.example.energymonitor.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record GenerationRequest(
        @NotNull(message = "Plant is required") Long plantId,
        @NotNull(message = "Date is required") LocalDate recordDate,
        @NotNull(message = "Actual MWh is required") @PositiveOrZero(message = "Actual MWh cannot be negative") Double actualMwh,
        @NotNull(message = "Forecast MWh is required") @PositiveOrZero(message = "Forecast MWh cannot be negative") Double forecastMwh
) {
}