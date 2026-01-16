package com.parking.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@Data
@Schema(description = "Владелец авто")
public class Owner {

    @Schema(description = "Уникальный идентификатор владельца", accessMode = Schema.AccessMode.READ_ONLY)
    private Integer id;
    @Schema(description = "Полное имя владельца", example = "Joe Doe")
    private String fullName;
    @Schema(description = "Время создания владельца владельца", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createdAt;
    public Owner() {
        this.createdAt = LocalDateTime.now();
    }
    public Owner(String fullName) {
        this.fullName = fullName;
        this.createdAt = LocalDateTime.now();
    }
    public Owner(Integer id, String fullName) {
        this.id = id;
        this.fullName = fullName;
        this.createdAt = LocalDateTime.now();
    }

}
