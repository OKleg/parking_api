package com.parking.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car {
    private Integer id;
    private String licensePlate;
    private Integer ownerId;
    private LocalDateTime createdAt;


    private String ownerName;

    public Car(String licensePlate, Integer ownerId) {
        this.licensePlate = licensePlate;
        this.ownerId = ownerId;
        this.createdAt = LocalDateTime.now();
    }

 }
