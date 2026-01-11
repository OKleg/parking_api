package com.parking.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSpot {
    private Integer id;
    private String spotNumber;
    private Boolean isOccupied;

    public ParkingSpot(String spotNumber) {
        this.spotNumber = spotNumber;
        this.isOccupied = false;
    }
}
