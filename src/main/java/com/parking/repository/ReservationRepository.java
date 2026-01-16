package com.parking.repository;

import com.parking.model.Reservation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ReservationRepository {

    private final JdbcTemplate jdbcTemplate;

    // RowMapper для JOIN запроса с авто, владельцем и местом
    private final RowMapper<Reservation> reservationRowMapper = (rs, rowNum) -> {
        Reservation reservation = new Reservation();
        reservation.setId(rs.getInt("id"));
        reservation.setCarId(rs.getInt("car_id"));
        reservation.setSpotId(rs.getInt("spot_id"));
        reservation.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());

        Timestamp endTime = rs.getTimestamp("end_time");
        if (endTime != null) {
            reservation.setEndTime(endTime.toLocalDateTime());
        }

        reservation.setIsPaid(rs.getBoolean("is_paid"));
        reservation.setLicensePlate(rs.getString("license_plate"));
        reservation.setOwnerName(rs.getString("owner_name"));
        reservation.setSpotNumber(rs.getString("spot_number"));

        return reservation;
    };

    public ReservationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Reservation> findAll() {
        String sql = """
            SELECT r.*, c.license_plate as license_plate, o.full_name as owner_name, p.spot_number as spot_number
            FROM reservations r
            JOIN cars c ON r.car_id = c.id
            JOIN owners o ON c.owner_id = o.id
            JOIN parking_spots p ON r.spot_id = p.id
            ORDER BY r.start_time DESC
            """;
        return jdbcTemplate.query(sql, reservationRowMapper);
    }
    public List<Reservation> findAllActive() {
        String sql = """
            SELECT r.*, c.license_plate as license_plate, o.full_name as owner_name, p.spot_number as spot_number
            FROM reservations r
            JOIN cars c ON r.car_id = c.id
            JOIN owners o ON c.owner_id = o.id
            JOIN parking_spots p ON r.spot_id = p.id
            WHERE r.end_time IS NULL
            ORDER BY r.start_time DESC
            """;
        return jdbcTemplate.query(sql, reservationRowMapper);
    }

    public Optional<Reservation> findById(Integer id) {
        String sql = """
            SELECT r.*, c.license_plate as license_plate, o.full_name as owner_name, p.spot_number as spot_number
            FROM reservations r
            JOIN cars c ON r.car_id = c.id
            JOIN owners o ON c.owner_id = o.id
            JOIN parking_spots p ON r.spot_id = p.id
            WHERE r.id = ?
            """;
        try {
            Reservation reservation = jdbcTemplate.queryForObject(sql, reservationRowMapper, id);
            return Optional.ofNullable(reservation);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    // Поиск брони по номеру авто
    public List<Reservation> findByLicensePlateContaining(String searchTerm) {
        String sql = """
            SELECT r.*, c.license_plate as license_plate, o.full_name as owner_name, p.spot_number as spot_number
            FROM reservations r
            JOIN cars c ON r.car_id = c.id
            JOIN owners o ON c.owner_id = o.id
            JOIN parking_spots p ON r.spot_id = p.id
            WHERE c.license_plate ILIKE ? 
            AND r.end_time IS NULL
            ORDER BY r.start_time DESC
            """;
        return jdbcTemplate.query(sql, reservationRowMapper, "%" + searchTerm + "%");
    }

    // Поиск брони по ФИО владельца
    public List<Reservation> findByOwnerNameContaining(String searchTerm) {
        String sql = """
            SELECT r.*, c.license_plate as license_plate, o.full_name as owner_name, p.spot_number as spot_number
            FROM reservations r
            JOIN cars c ON r.car_id = c.id
            JOIN owners o ON c.owner_id = o.id
            JOIN parking_spots p ON r.spot_id = p.id
            WHERE o.full_name ILIKE ? 
            AND r.end_time IS NULL
            ORDER BY r.start_time DESC
            """;
        return jdbcTemplate.query(sql, reservationRowMapper, "%" + searchTerm + "%");
    }

    // Создание новой брони
    public Reservation save(Reservation reservation) {
        String sql = "INSERT INTO reservations (car_id, spot_id, start_time, is_paid) VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setInt(1, reservation.getCarId());
            ps.setInt(2, reservation.getSpotId());
            ps.setTimestamp(3, Timestamp.valueOf(reservation.getStartTime()));
            ps.setBoolean(4, reservation.getIsPaid());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            reservation.setId(keyHolder.getKey().intValue());
        }

        return reservation;
    }

    // Обновление статуса оплаты
    public void updatePaymentStatus(Integer id, boolean isPaid) {
        String sql = "UPDATE reservations SET is_paid = ? WHERE id = ?";
        jdbcTemplate.update(sql, isPaid, id);
    }

    // Завершение брони (освобождение места)
    public void completeReservation(Integer id) {
        String sql = "UPDATE reservations SET end_time = ? WHERE id = ?";
        jdbcTemplate.update(sql, Timestamp.valueOf(LocalDateTime.now()), id);
    }

    // Проверить, занято ли место
    public boolean isSpotOccupied(Integer spotId) {
        String sql = """
            SELECT COUNT(*) FROM reservations 
            WHERE spot_id = ? AND end_time IS NULL
            """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, spotId);
        return count != null && count > 0;
    }

    // Проверить, есть ли активная бронь у автомобиля
    public boolean hasActiveReservation(Integer carId) {
        String sql = """
            SELECT COUNT(*) FROM reservations 
            WHERE car_id = ? AND end_time IS NULL
            """;
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, carId);
        return count != null && count > 0;
    }
    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM reservations WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}