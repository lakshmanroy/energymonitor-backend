package com.example.energymonitor.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

// Hibernate may have created plants.type as a MySQL ENUM('SOLAR','WIND'), which ddl-auto=update
// does not widen. Converting it to VARCHAR keeps existing values and allows the new types.
@Component
public class EnergyTypeColumnFix implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    public EnergyTypeColumnFix(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        String type = jdbc.queryForObject(
                "SELECT DATA_TYPE FROM information_schema.columns WHERE table_schema = DATABASE() "
                        + "AND table_name = 'plants' AND column_name = 'type'", String.class);
        if ("enum".equalsIgnoreCase(type)) {
            jdbc.execute("ALTER TABLE plants MODIFY COLUMN type VARCHAR(20) NOT NULL");
        }
    }
}
