package com.parking.controller;

import com.parking.model.ParkingSpot;
import com.parking.repository.ParkingSpotRepository;
import com.parking.repository.ReservationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/parking_spots")
@Tag(name = "Parking spots")
public class ParkingSpotController {
    private final ParkingSpotRepository spotRepository;

    public ParkingSpotController( ParkingSpotRepository spotRepository ) {
        this.spotRepository = spotRepository;
    }

    // GET /api/parking_spots
    @Operation(summary = "Получить все парковочные места")
    @GetMapping
    public ResponseEntity<List<ParkingSpot>> getAllSpots() {
        List<ParkingSpot> spots = spotRepository.findAll();
        return ResponseEntity.ok(spots);
    }

    // POST /api/parking_spots
    @Operation(summary = "Создать новое парковочное место")
    @PostMapping
    public ResponseEntity<?> createSpot( @RequestBody ParkingSpot spot) {
        if (spot.getSpotNumber() == null || spot.getSpotNumber().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Номер места необходим");
        }
        String spotNumber = spot.getSpotNumber().trim();

        if (spotRepository.existsBySpotNumber(spotNumber)) {
            return ResponseEntity.badRequest()
                    .body("Место с номером '" + spotNumber + "' уже существует");
        }
        ParkingSpot newSpot = new ParkingSpot(spot.getSpotNumber().trim());
        try {
            ParkingSpot savedSpot = spotRepository.save(newSpot);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSpot);
        } catch (Exception e) {
            System.out.println("Exception in createOwner: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Exception: " + e.getMessage());
        }
    }

    // GET /api/parking_spots/search?query=...
    @Operation(summary = "Поиск по номеру парковочного места")
    @GetMapping("/search")
    public ResponseEntity<List<ParkingSpot>> searchParkingSpots(@RequestParam String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(spotRepository.findAll());
        }
        List<ParkingSpot> parkingSpots = spotRepository.findBySpotNumberContaining(query.trim());
        return ResponseEntity.ok(parkingSpots);
    }

    // GET /api/parking_spots/{id}
    @Operation(summary = "Получить парковочное место по ID")
    @GetMapping("/{id}")
    public ResponseEntity<ParkingSpot> getParkingSpotById(@PathVariable Integer id) {
        return spotRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
