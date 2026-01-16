package com.parking.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Бронирование")
public class Reservation {
    @Schema(description = "Уникальный идентификатор брони", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer id;
    @Schema(description = "Уникальный идентификатор авто")
    private Integer carId;
    @Schema(description = "Уникальный идентификатор места")
    private Integer spotId;
    @Schema(description = "Начало брони")
    private LocalDateTime startTime;
    @Schema(description = "Конец брони")
    private LocalDateTime endTime;
    @Schema(description = "Оплата брони", example = "false")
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
