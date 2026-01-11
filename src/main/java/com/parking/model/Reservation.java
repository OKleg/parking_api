package com.parking.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    private Integer id;
    private Integer carId;
    private Integer spotId;
    private String spot_number;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean isPaid;

    private String licensePlate;
    private String ownerName;
    private String spotNumber;

    public Reservation(Integer carId, Integer spotId) {
        this.carId = carId;
        this.spotId = spotId;
        this.startTime = LocalDateTime.now();
        this.isPaid = false;
    }
}
