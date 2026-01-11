package com.parking.model;

import java.time.LocalDateTime;

public class Reservations {
    private Integer id;
    private Integer carId;
    private Integer spotId;
    private String spot_number;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean isPaid;
}
