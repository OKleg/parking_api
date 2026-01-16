package com.parking.repository;

import com.parking.model.Car;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class CarRepository {

    private final JdbcTemplate jdbcTemplate;



    public CarRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    private final RowMapper<Car> carRowMapper = (rs, rowNum) -> {
        Car car = new Car();
        car.setId(rs.getInt("id"));
        car.setLicensePlate(rs.getString("license_plate"));
        car.setOwnerId(rs.getInt("owner_id"));
        car.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return car;
    };

    private final RowMapper<Car> carWithOwnerRowMapper = (rs, rowNum) -> {
        Car car = new Car();
        car.setId(rs.getInt("c.id"));
        car.setLicensePlate(rs.getString("c.license_plate"));
        car.setOwnerId(rs.getInt("c.owner_id"));
        car.setOwnerName(rs.getString("o.full_name"));
        car.setCreatedAt(rs.getTimestamp("c.created_at").toLocalDateTime());
        return car;
    };

    // Найти все машины
    public List<Car> findAll() {
        String sql = """
            SELECT c.*, o.full_name as owner_name 
            FROM cars c 
            JOIN owners o ON c.owner_id = o.id 
            ORDER BY c.created_at DESC
            """;
        return jdbcTemplate.query(sql, carWithOwnerRowMapper);
    }
    // Найти по машину по id
    public Optional<Car> findById(Integer id) {
        String sql = """
            SELECT c.*, o.full_name as owner_name 
            FROM cars c 
            JOIN owners o ON c.owner_id = o.id 
            WHERE c.id = ?
            """;
        try {
            Car car = jdbcTemplate.queryForObject(sql, carWithOwnerRowMapper, id);
            return Optional.ofNullable(car);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
    // Найти машину по номеру
    public List<Car> findByLicensePlateContaining(String searchTerm) {
        String sql = """
            SELECT c.*, o.full_name as owner_name 
            FROM cars c 
            JOIN owners o ON c.owner_id = o.id 
            WHERE c.license_plate ILIKE ? 
            ORDER BY c.license_plate
            """;
        return jdbcTemplate.query(sql, carWithOwnerRowMapper, "%" + searchTerm + "%");
    }
    // Найти машину по владельцу
    public List<Car> findByOwnerId(Integer ownerId) {
        String sql = "SELECT * FROM cars WHERE owner_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, carRowMapper, ownerId);
    }
    // Сохранить машину
    public Car save(Car car) {
        String sql = "INSERT INTO cars (license_plate, owner_id, created_at) VALUES (?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, car.getLicensePlate());
            ps.setInt(2, car.getOwnerId());
            ps.setTimestamp(3, Timestamp.valueOf(car.getCreatedAt()));
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            car.setId(keyHolder.getKey().intValue());
        }

        return car;
    }
    //Обновить запись о машине
    public Car update(Car car) {
        String sql = "UPDATE cars SET license_plate = ?, owner_id = ? WHERE id = ?";
        jdbcTemplate.update(sql, car.getLicensePlate(), car.getOwnerId(), car.getId());
        return car;
    }
    // Удалить запись о машине
    public boolean delete(Integer id) {
        String sql = "DELETE FROM cars WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        return rowsAffected > 0;
    }
    // Существует ли запись о машине
    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM cars WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}