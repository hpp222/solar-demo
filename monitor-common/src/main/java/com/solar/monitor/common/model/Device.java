package com.solar.monitor.common.model;

import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * Solar device entity
 * Represents a solar panel or energy storage device
 */
@Data
public class Device implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String deviceId;
    private String deviceName;
    private String deviceType; // SOLAR_PANEL, BATTERY, INVERTER
    private String location;
    private String status; // ONLINE, OFFLINE, FAULT
    private Double currentPower; // Current power output in kW
    private Double totalEnergy; // Total energy generated in kWh
    private Date installDate;
    private Date lastUpdateTime;
    private String firmwareVersion;

    /**
     * Check if device is operational
     */
    public boolean isOperational() {
        return "ONLINE".equals(status);
    }

    /**
     * Calculate efficiency percentage
     * This method will have compatibility issues when upgrading
     */
    public Double calculateEfficiency(Double ratedPower) {
        if (ratedPower == null || ratedPower == 0) {
            return 0.0;
        }
        return (currentPower / ratedPower) * 100;
    }
}