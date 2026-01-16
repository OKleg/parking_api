package com.parking.controller;

import com.parking.model.Car;
import com.parking.repository.CarRepository;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cars")
@Tag(name = "Cars")
public class CarController {

    private final CarRepository carRepository;

    public CarController(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    // GET /api/cars
    @Operation(summary = "Получить все автомобили")
    @GetMapping
    public ResponseEntity<List<Car>> getAllCars() {
        List<Car> cars = carRepository.findAll();
        return ResponseEntity.ok(cars);
    }

    // GET /api/cars/search?query=...
    @Operation(summary = "Поиск по номеру авто")
    @GetMapping("/search")
    public ResponseEntity<List<Car>> searchCars(@RequestParam String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(carRepository.findAll());
        }
        List<Car> cars = carRepository.findByLicensePlateContaining(query.trim());
        return ResponseEntity.ok(cars);
    }

    // GET /api/cars/{id}  
    @Operation(summary = "Получить авто по ID")
    @GetMapping("/{id}")
    public ResponseEntity<Car> getCarById(@PathVariable Integer id) {
        return carRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // POST /api/cars
    @Operation(summary = "Создать новый автомобиль")
    @PostMapping
    public ResponseEntity<?> createCar(@RequestBody Car car) {
        try {
            if (car.getLicensePlate() == null || car.getLicensePlate().trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            Car newCar = new Car(car.getLicensePlate().trim(), car.getOwnerId());
            Car savedCar = carRepository.save(newCar);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCar);
        } catch (Exception e) {
            System.out.println("Exception in createCar: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Exception: " + e.getMessage());
        }
    }

    // PUT /api/cars/{id}
    @Operation(summary = "Обновить запись о машине")
    @PutMapping("/{id}")
    public ResponseEntity<Car> updateCar(@PathVariable Integer id, @RequestBody Car car) {
        if (!carRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        if (car.getLicensePlate() == null || car.getLicensePlate().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        car.setId(id);
        Car updatedCar = carRepository.update(car);
        return ResponseEntity.ok(updatedCar);
    }
    // DELETE /api/cars/{id} - удалить владельца
    @Operation(summary = "Удалить авто")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Integer id) {
        if (!carRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        boolean deleted = carRepository.delete(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
