package com.parking.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Парковочное место")
public class ParkingSpot {
    @Schema(description = "Уникальный идентификатор места", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer id;
    @Schema(description = "Номер парковочного места", example = "A-00")
    private String spotNumber;
    @Schema(description = "Занятость парковочного места", example = "false")
    private Boolean isOccupied;

    public ParkingSpot(String spotNumber) {
        this.spotNumber = spotNumber;
        this.isOccupied = false;
    }
}
