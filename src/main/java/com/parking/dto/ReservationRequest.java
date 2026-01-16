package com.parking.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReservationRequest {
    @NotNull(message = "необходим carId")
    private Integer carId;

    @NotNull(message = "необходим spotId")
    private Integer spotId;
}