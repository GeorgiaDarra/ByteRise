package com.byterise.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TelemetryResponse {
    
   private final String doors;
    private final String powerstate;
    private final double totalEnergyConsumed;

    @JsonCreator
    public TelemetryResponse(
            @JsonProperty("doors") String doors,
            @JsonProperty("powerstate") String powerstate,
            @JsonProperty("totalEnergyConsumed") double totalEnergyConsumed) {
        this.doors = doors;
        this.powerstate = powerstate;
        this.totalEnergyConsumed = totalEnergyConsumed;
    }

    public String getDoors() {
        return doors;
    }

    public String getPowerstate() {
        return powerstate;
    }

    public double getTotalEnergyConsumed() {
        return totalEnergyConsumed;
    }

    @Override
    public String toString() {
        return "doors: " + doors
                + ", powerstate: " + powerstate
                + ", totalEnergyConsumed: " + totalEnergyConsumed;
    }
}
