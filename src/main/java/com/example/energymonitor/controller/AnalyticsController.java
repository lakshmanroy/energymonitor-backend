package com.example.energymonitor.controller;

import com.example.energymonitor.dto.GenerationResponse;
import com.example.energymonitor.model.EnergyType;
import com.example.energymonitor.model.Plant;
import com.example.energymonitor.service.GenerationService;
import com.example.energymonitor.service.PlantService;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    public record Period(LocalDate date, double actual, double forecast, double solar, double wind) {}
    public record Rank(Long id, String name, EnergyType type, double actual, Double performance, Double utilization) {}
    public record Analytics(int totalPlants, double capacityMw, double actual, double forecast,
                            Double performance, Double utilization, long alerts,
                            List<Period> periods, List<Rank> ranking) {}

    private final GenerationService generationService;
    private final PlantService plantService;

    public AnalyticsController(GenerationService generationService, PlantService plantService) {
        this.generationService = generationService;
        this.plantService = plantService;
    }

    @GetMapping
    public Analytics get(@RequestParam(defaultValue = "daily") String range) {
        LocalDate today = LocalDate.now();
        LocalDate from = switch (range) {
            case "daily" -> today.minusDays(29);
            case "weekly" -> bucket(today, range).minusWeeks(11);
            case "monthly" -> bucket(today, range).minusMonths(11);
            case "yearly" -> bucket(today, range).minusYears(4);
            default -> throw new IllegalArgumentException("range must be daily, weekly, monthly or yearly");
        };

        List<GenerationResponse> rows = generationService.getAll().stream()
                .filter(r -> !r.recordDate().isBefore(from) && !r.recordDate().isAfter(today))
                .toList();
        List<Plant> plants = plantService.getAll();

        Map<LocalDate, double[]> totals = new TreeMap<>();
        for (GenerationResponse r : rows) {
            double[] t = totals.computeIfAbsent(bucket(r.recordDate(), range), d -> new double[4]);
            t[0] += r.actualMwh();
            t[1] += r.forecastMwh();
            if (r.type() == EnergyType.SOLAR) t[2] += r.actualMwh();
            if (r.type() == EnergyType.WIND) t[3] += r.actualMwh();
        }
        List<Period> periods = totals.entrySet().stream()
                .map(e -> new Period(e.getKey(), round(e.getValue()[0]), round(e.getValue()[1]),
                        round(e.getValue()[2]), round(e.getValue()[3])))
                .toList();

        List<Rank> ranking = new ArrayList<>();
        double possibleAll = 0;
        for (Plant p : plants) {
            List<GenerationResponse> own = rows.stream().filter(r -> r.plantId().equals(p.getId())).toList();
            double actual = own.stream().mapToDouble(GenerationResponse::actualMwh).sum();
            double forecast = own.stream().mapToDouble(GenerationResponse::forecastMwh).sum();
            double possible = p.getCapacityMw() * 24 * own.size(); // one record = one day
            possibleAll += possible;
            ranking.add(new Rank(p.getId(), p.getName(), p.getType(), round(actual),
                    percent(actual, forecast), percent(actual, possible)));
        }
        ranking.sort(Comparator.comparing(Rank::performance, Comparator.nullsLast(Comparator.reverseOrder())));

        double actual = rows.stream().mapToDouble(GenerationResponse::actualMwh).sum();
        double forecast = rows.stream().mapToDouble(GenerationResponse::forecastMwh).sum();

        return new Analytics(plants.size(),
                round(plants.stream().mapToDouble(Plant::getCapacityMw).sum()),
                round(actual), round(forecast), percent(actual, forecast), percent(actual, possibleAll),
                rows.stream().filter(GenerationResponse::alert).count(), periods, ranking);
    }

    public record PlantStats(double actual, double forecast, Double performance, Double utilization,
                             long alerts, String health) {}

    // Last 30 days. Health compares the shortfall against forecast with the plant's alert threshold.
    @GetMapping("/plants/{id}")
    public PlantStats plant(@PathVariable Long id) {
        Plant p = plantService.getById(id);
        LocalDate today = LocalDate.now();
        List<GenerationResponse> rows = generationService.getByPlant(id).stream()
                .filter(r -> !r.recordDate().isBefore(today.minusDays(29)) && !r.recordDate().isAfter(today))
                .toList();
        double actual = rows.stream().mapToDouble(GenerationResponse::actualMwh).sum();
        double forecast = rows.stream().mapToDouble(GenerationResponse::forecastMwh).sum();
        Double performance = percent(actual, forecast);
        String health = "NO DATA";
        if (performance != null) {
            double shortfall = 100 - performance;
            double limit = p.getAlertThresholdPercent();
            health = shortfall <= limit ? "HEALTHY" : shortfall <= 2 * limit ? "WARNING" : "CRITICAL";
        }
        return new PlantStats(round(actual), round(forecast), performance,
                percent(actual, p.getCapacityMw() * 24 * rows.size()),
                rows.stream().filter(GenerationResponse::alert).count(), health);
    }

    private static LocalDate bucket(LocalDate d, String range) {
        return switch (range) {
            case "weekly" -> d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case "monthly" -> d.withDayOfMonth(1);
            case "yearly" -> d.withDayOfYear(1);
            default -> d;
        };
    }

    private static double round(double v) {
        return GenerationService.round2(v);
    }

    private static Double percent(double part, double whole) {
        return whole == 0 ? null : round(part / whole * 100);
    }
}
