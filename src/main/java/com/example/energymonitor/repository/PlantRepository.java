package com.example.energymonitor.repository;

import com.example.energymonitor.model.Plant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlantRepository extends JpaRepository<Plant, Long> {

}