package com.parking.controller;

import com.parking.dto.ReservationRequest;
import com.parking.model.Owner;
import com.parking.model.Reservation;
import com.parking.repository.CarRepository;
import com.parking.repository.ParkingSpotRepository;
import com.parking.repository.ReservationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;;

@RestController
@RequestMapping("/reservations")
@Tag(name = "Reservations")
public class ReservationController {

    private final ReservationRepository reservationRepository;
    private final ParkingSpotRepository spotRepository;
    private final CarRepository carRepository;

    public ReservationController(ReservationRepository reservationRepository,
                                 ParkingSpotRepository spotRepository,
                                 CarRepository carRepository) {
        this.reservationRepository = reservationRepository;
        this.spotRepository = spotRepository;
        this.carRepository = carRepository;
    }

    // GET /api/reservations/all - все брони (включая завершенные)
    @Operation(summary = "Все брони")
    @GetMapping("/all")
    public ResponseEntity<List<Reservation>> getAllReservations() {
        List<Reservation> reservations = reservationRepository.findAll();
        return ResponseEntity.ok(reservations);
    }

    // GET /api/reservations - все активные брони
    @Operation(summary = "Все активные брони")
    @GetMapping
    public ResponseEntity<List<Reservation>> getActiveReservations() {
        List<Reservation> reservations = reservationRepository.findAllActive();
        return ResponseEntity.ok(reservations);
    }
    // GET /api/reservations/{id}
    @Operation(summary = "Получить бронь по ID")
    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getReservationById(@PathVariable Integer id) {
        return reservationRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    // GET /api/reservations/search-by-car?licensePlate=... - поиск по номеру авто
    @Operation(summary = "Поиск брони по номеру авто")
    @GetMapping("/search-by-car")
    public ResponseEntity<List<Reservation>> searchByCar(@RequestParam String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            return ResponseEntity.ok(reservationRepository.findAllActive());
        }
        List<Reservation> reservations = reservationRepository.findByLicensePlateContaining(licensePlate.trim());
        return ResponseEntity.ok(reservations);
    }

    // GET /api/reservations/search-by-owner?ownerName=... - поиск по ФИО владельца
    @Operation(summary = "Поиск брони по ФИО владельца")
    @GetMapping("/search-by-owner")
    public ResponseEntity<List<Reservation>> searchByOwner(@RequestParam String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            return ResponseEntity.ok(reservationRepository.findAllActive());
        }
        List<Reservation> reservations = reservationRepository.findByOwnerNameContaining(ownerName.trim());
        return ResponseEntity.ok(reservations);
    }

    // POST /api/reservations - создать новую бронь
    @Operation(summary = "Создать новую бронь")
    @PostMapping
    public ResponseEntity<?> createReservation(@Valid @RequestBody ReservationRequest request) {
        Integer carId = request.getCarId();
        Integer spotId = request.getSpotId();

     /*   if (carId == null || spotId == null) {
            return ResponseEntity.badRequest().body("Необходимо указать carId и spotId");
        }*/

        // Проверка существования авто и места
        if (!carRepository.existsById(carId)) {
            return ResponseEntity.badRequest().body("Автомобиль не найден");
        }

        if (!spotRepository.existsById(spotId)) {
            return ResponseEntity.badRequest().body("Парковочное место не найдено");
        }

        // Проверка, не занято ли уже место
        if (reservationRepository.isSpotOccupied(spotId)) {
            return ResponseEntity.badRequest().body("Место уже занято");
        }

        // Проверка, нет ли уже активной брони у авто
        if (reservationRepository.hasActiveReservation(carId)) {
            return ResponseEntity.badRequest().body("У автомобиля уже есть активная бронь");
        }

        // Создание брони
        Reservation reservation = new Reservation(carId, spotId);
        Reservation savedReservation = reservationRepository.save(reservation);

        // Обновление статуса места
        spotRepository.updateOccupiedStatus(spotId, true);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedReservation);
    }

    // POST /api/reservations/{id}/pay - отметить оплату
    @Operation(summary = "Отметить оплату брони")
    @PostMapping("/{id}/pay")
    public ResponseEntity<?> markAsPaid(@PathVariable Integer id) {
        if (!reservationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        reservationRepository.updatePaymentStatus(id, true);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Оплата подтверждена");
        response.put("reservationId", id);

        return ResponseEntity.ok(response);
    }

    // POST /api/reservations/{id}/complete - завершить бронь
    @Operation(summary = "Завершить бронь")
    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeReservation(@PathVariable Integer id) {
        if (!reservationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        // Получаем бронь, чтобы узнать spotId
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Бронь не найдена"));

        // Завершаем бронь
        reservationRepository.completeReservation(id);

        // Освобождаем место
        spotRepository.updateOccupiedStatus(reservation.getSpotId(), false);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Бронь завершена, место освобождено");
        response.put("reservationId", id);

        return ResponseEntity.ok(response);
    }
}
