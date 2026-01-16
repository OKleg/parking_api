package com.parking.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReservationRequest {
    @NotNull(message = "carId is required")
    private Integer carId;

    @NotNull(message = "spotId is required")
    private Integer spotId;
}