package com.parking.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Car {
    private Integer id;
    private String licensePlate;
    private Integer OwnerId;
    private LocalDateTime createdAt;
 }
