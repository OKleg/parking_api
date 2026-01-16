package com.parking.repository;

import com.parking.model.ParkingSpot;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ParkingSpotRepository {

    private final JdbcTemplate jdbcTemplate;

    public ParkingSpotRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<ParkingSpot> parkingSpotRowMapper = (rs, rowNum) -> {
        ParkingSpot parkingSpot = new ParkingSpot();
        parkingSpot.setId(rs.getInt("id"));
        parkingSpot.setSpotNumber(rs.getString("spot_number"));
        parkingSpot.setIsOccupied(rs.getBoolean("is_occupied"));
        return parkingSpot;
    };

    // Найти все места
    public List<ParkingSpot> findAll() {
        String sql = "SELECT * FROM parking_spots ORDER BY spot_number DESC";
        return jdbcTemplate.query(sql, parkingSpotRowMapper);
    }

    // Найти место по ID
    public Optional<ParkingSpot> findById(Integer id) {
        String sql = "SELECT * FROM parking_spots WHERE id = ?";
        try {
            ParkingSpot parkingSpot = jdbcTemplate.queryForObject(sql, parkingSpotRowMapper, id);
            return Optional.ofNullable(parkingSpot);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    // Поиск места по номеру (частичное совпадение)
    public List<ParkingSpot> findBySpotNumberContaining(String searchTerm) {
        String sql = "SELECT * FROM parking_spots WHERE spot_number ILIKE ? ORDER BY spot_number";
        return jdbcTemplate.query(sql, parkingSpotRowMapper, "%" + searchTerm + "%");
    }

    // Сохранить новое место
    public ParkingSpot save(ParkingSpot parkingSpot) {
        String sql = "INSERT INTO parking_spots (spot_number, is_occupied) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, parkingSpot.getSpotNumber());
            ps.setBoolean(2, parkingSpot.getIsOccupied());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            parkingSpot.setId(keyHolder.getKey().intValue());
        }

        return parkingSpot;
    }

    // Обновить место
    public ParkingSpot update(ParkingSpot parkingSpot) {
        String sql = "UPDATE parking_spots SET spot_number = ?, is_occupied = ?  WHERE id = ?";
        jdbcTemplate.update(sql, parkingSpot.getSpotNumber(), parkingSpot.getIsOccupied(), parkingSpot.getId());
        return parkingSpot;
    }

    // Удалить место
    public boolean delete(Integer id) {
        String sql = "DELETE FROM parking_spots WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        return rowsAffected > 0;
    }

    // Проверить, существует ли место
    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM parking_spots WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    // Проверить, существует ли место по номеру
    public boolean existsBySpotNumber(String spotNumber) {
        String sql = "SELECT COUNT(*) FROM parking_spots WHERE spot_number = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, spotNumber);
        return count != null && count > 0;
    }

    public void updateOccupiedStatus(Integer spotId, boolean isOccupied) {
        String sql = "UPDATE parking_spots SET is_occupied = ?  WHERE id = ?";
        jdbcTemplate.update(sql, isOccupied, spotId);
    }
}
