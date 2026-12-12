package com.example.energymonitor.dto;

import java.time.LocalDate;

public record TrendPoint(LocalDate date, double actualMwh, double forecastMwh) {
}