package com.example.energymonitor.service;

import com.example.energymonitor.dto.DashboardSummary;
import com.example.energymonitor.dto.GenerationResponse;
import com.example.energymonitor.dto.TrendPoint;
import com.example.energymonitor.repository.PlantRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class DashboardService {

    private final PlantRepository plantRepository;
    private final GenerationService generationService;

    public DashboardService(PlantRepository plantRepository, GenerationService generationService) {
        this.plantRepository = plantRepository;
        this.generationService = generationService;
    }

    public DashboardSummary getSummary() {
        List<GenerationResponse> all = generationService.getAll();
        double actual = all.stream().mapToDouble(GenerationResponse::actualMwh).sum();
        double forecast = all.stream().mapToDouble(GenerationResponse::forecastMwh).sum();
        double deviation = forecast == 0 ? 0.0 : ((actual - forecast) / forecast) * 100.0;
        long alerts = all.stream().filter(GenerationResponse::alert).count();

        return new DashboardSummary(
                plantRepository.count(),
                all.size(),
                GenerationService.round2(actual),
                GenerationService.round2(forecast),
                GenerationService.round2(deviation),
                alerts
        );
    }

    // Daily totals (all plants combined) for the latest N dates in the data
    public List<TrendPoint> getTrend(int days) {
        Map<LocalDate, double[]> byDate = new TreeMap<>();
        for (GenerationResponse r : generationService.getAll()) {
            double[] totals = byDate.computeIfAbsent(r.recordDate(), d -> new double[2]);
            totals[0] += r.actualMwh();
            totals[1] += r.forecastMwh();
        }

        List<TrendPoint> points = new ArrayList<>();
        for (Map.Entry<LocalDate, double[]> entry : byDate.entrySet()) {
            points.add(new TrendPoint(
                    entry.getKey(),
                    GenerationService.round2(entry.getValue()[0]),
                    GenerationService.round2(entry.getValue()[1])));
        }

        int from = Math.max(0, points.size() - Math.max(days, 1));
        return new ArrayList<>(points.subList(from, points.size()));
    }
}