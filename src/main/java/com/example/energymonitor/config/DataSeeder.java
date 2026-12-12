package com.example.energymonitor.config;

import com.example.energymonitor.model.EnergyType;
import com.example.energymonitor.model.GenerationRecord;
import com.example.energymonitor.model.Plant;
import com.example.energymonitor.repository.GenerationRecordRepository;
import com.example.energymonitor.repository.PlantRepository;
import com.example.energymonitor.service.GenerationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Component
public class DataSeeder implements CommandLineRunner {

    private final PlantRepository plantRepository;
    private final GenerationRecordRepository recordRepository;

    public DataSeeder(PlantRepository plantRepository, GenerationRecordRepository recordRepository) {
        this.plantRepository = plantRepository;
        this.recordRepository = recordRepository;
    }

    private Plant newPlant(String name, EnergyType type, String location, double capacityMw, double threshold) {
        Plant plant = new Plant();
        plant.setName(name);
        plant.setType(type);
        plant.setLocation(location);
        plant.setCapacityMw(capacityMw);
        plant.setAlertThresholdPercent(threshold);
        return plantRepository.save(plant);
    }

    @Override
    public void run(String... args) {
        if (plantRepository.count() > 0) {
            return; // data already exists
        }

        List<Plant> plants = List.of(
                newPlant("Sunrise Solar Park", EnergyType.SOLAR, "Rajasthan", 50, 10),
                newPlant("Windy Ridge Farm", EnergyType.WIND, "Tamil Nadu", 80, 12),
                newPlant("Green Valley Solar", EnergyType.SOLAR, "Karnataka", 30, 10)
        );

        Random random = new Random(42);
        LocalDate today = LocalDate.now();

        for (Plant plant : plants) {
            double base = plant.getCapacityMw() * (plant.getType() == EnergyType.SOLAR ? 5.0 : 8.0);
            for (int i = 13; i >= 0; i--) {
                double forecast = GenerationService.round2(base * (0.9 + random.nextDouble() * 0.2));
                double actual = GenerationService.round2(forecast * (0.8 + random.nextDouble() * 0.4));

                GenerationRecord record = new GenerationRecord();
                record.setPlant(plant);
                record.setRecordDate(today.minusDays(i));
                record.setForecastMwh(forecast);
                record.setActualMwh(actual);
                recordRepository.save(record);
            }
        }
    }
}