package com.example.energymonitor.repository;

import com.example.energymonitor.model.GenerationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface GenerationRecordRepository extends JpaRepository<GenerationRecord, Long> {

    List<GenerationRecord> findAllByOrderByRecordDateDescIdDesc();

    List<GenerationRecord> findByPlantIdOrderByRecordDateDesc(Long plantId);

    boolean existsByPlantIdAndRecordDate(Long plantId, LocalDate recordDate);
}