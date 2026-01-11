package com.parking.model;

import lombok.Data;

@Data
public class ParkingSpot {
    private Integer id;
    private String spotNumber;
    private Boolean isOccupied;
}
