package com.parking.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Owner {
    private Integer id;
    private String fullName;

    public Owner(String fullName) {
        this.fullName = fullName;
    }
}
