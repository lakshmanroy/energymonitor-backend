package com.example.energymonitor.controller;

import com.example.energymonitor.dto.GenerationResponse;
import com.example.energymonitor.service.GenerationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final GenerationService generationService;

    public ReportController(GenerationService generationService) {
        this.generationService = generationService;
    }

    @GetMapping("/generation.csv")
    public ResponseEntity<String> generationReport() {
        StringBuilder csv = new StringBuilder(
                "Date,Plant,Type,Actual MWh,Forecast MWh,Deviation MWh,Deviation %,Alert\n");

        for (GenerationResponse r : generationService.getAll()) {
            csv.append(r.recordDate()).append(',')
                    .append('"').append(r.plantName().replace("\"", "\"\"")).append('"').append(',')
                    .append(r.type()).append(',')
                    .append(r.actualMwh()).append(',')
                    .append(r.forecastMwh()).append(',')
                    .append(r.deviationMwh()).append(',')
                    .append(r.deviationPercent()).append(',')
                    .append(r.alert() ? "YES" : "NO").append('\n');
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=generation-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }
}