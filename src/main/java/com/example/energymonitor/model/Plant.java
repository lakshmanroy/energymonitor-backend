package com.example.energymonitor.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "plants")
public class Plant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Plant name is required")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Type is required (SOLAR or WIND)")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnergyType type;

    @NotBlank(message = "Location is required")
    @Column(nullable = false)
    private String location;

    @NotNull(message = "Capacity is required")
    @Positive(message = "Capacity must be greater than 0")
    @Column(nullable = false)
    private Double capacityMw;

    @NotNull(message = "Alert threshold is required")
    @Positive(message = "Alert threshold must be greater than 0")
    @Column(nullable = false)
    private Double alertThresholdPercent;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public EnergyType getType() { return type; }
    public void setType(EnergyType type) { this.type = type; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public Double getCapacityMw() { return capacityMw; }
    public void setCapacityMw(Double capacityMw) { this.capacityMw = capacityMw; }
    public Double getAlertThresholdPercent() { return alertThresholdPercent; }
    public void setAlertThresholdPercent(Double alertThresholdPercent) { this.alertThresholdPercent = alertThresholdPercent; }
}