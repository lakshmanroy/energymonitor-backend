package com.example.energymonitor.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "generation_records",
        uniqueConstraints = @UniqueConstraint(columnNames = {"plant_id", "record_date"}))
public class GenerationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plant_id", nullable = false)
    private Plant plant;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(nullable = false)
    private double actualMwh;

    @Column(nullable = false)
    private double forecastMwh;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Plant getPlant() { return plant; }
    public void setPlant(Plant plant) { this.plant = plant; }
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    public double getActualMwh() { return actualMwh; }
    public void setActualMwh(double actualMwh) { this.actualMwh = actualMwh; }
    public double getForecastMwh() { return forecastMwh; }
    public void setForecastMwh(double forecastMwh) { this.forecastMwh = forecastMwh; }
}