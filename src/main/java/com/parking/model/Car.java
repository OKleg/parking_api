package com.parking.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Schema(description = "Авто")
public class Car {
    @Schema(description = "Уникальный идентификатор авто", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer id;
    @Schema(description = "Номер авто", example = "м000яу61рус")
    private String licensePlate;
    @Schema(description = "Уникальный идентификатор владельца")
    private Integer ownerId;
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;

    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private String ownerName;

    public Car() {
        this.createdAt = LocalDateTime.now();
    }

    public Car(String licensePlate, Integer ownerId, LocalDateTime createdAt) {
        this.licensePlate = licensePlate;
        this.ownerId = ownerId;
        this.createdAt = createdAt;
    }

    public Car(String licensePlate, Integer ownerId) {
        this.licensePlate = licensePlate;
        this.ownerId = ownerId;
        this.createdAt = LocalDateTime.now();
    }


 }
