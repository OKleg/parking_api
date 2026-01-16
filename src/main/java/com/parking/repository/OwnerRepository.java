package com.parking.repository;

import com.parking.model.Owner;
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
public class OwnerRepository {

    private final JdbcTemplate jdbcTemplate;

    public OwnerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Owner> ownerRowMapper = (rs, rowNum) -> {
        Owner owner = new Owner();
        owner.setId(rs.getInt("id"));
        owner.setFullName(rs.getString("full_name"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            owner.setCreatedAt(createdAt.toLocalDateTime());
        }
        return owner;
    };
    // Найти всех владельцев
    public List<Owner> findAll() {
        String sql = "SELECT * FROM owners ORDER BY full_name DESC";
        return jdbcTemplate.query(sql, ownerRowMapper);
    }

    // Найти владельца по ID
    public Optional<Owner> findById(Integer id) {
        String sql = "SELECT * FROM owners WHERE id = ?";
        try {
            Owner owner = jdbcTemplate.queryForObject(sql, ownerRowMapper, id);
            return Optional.ofNullable(owner);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    // Поиск владельцев по ФИО (частичное совпадение)
    public List<Owner> findByFullNameContaining(String searchTerm) {
        String sql = "SELECT * FROM owners WHERE full_name ILIKE ? ORDER BY full_name";
        return jdbcTemplate.query(sql, ownerRowMapper, "%" + searchTerm + "%");
    }

    // Сохранить нового владельца
    public Owner save(Owner owner) {
        String sql = "INSERT INTO owners (full_name, created_at) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, owner.getFullName());
            ps.setTimestamp(2, Timestamp.valueOf(owner.getCreatedAt()));
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            owner.setId(keyHolder.getKey().intValue());
        }

        return owner;
    }

    // Обновить владельца
    public Owner update(Owner owner) {
        String sql = "UPDATE owners SET full_name = ? WHERE id = ?";
        jdbcTemplate.update(sql, owner.getFullName(), owner.getId());
        return owner;
    }

    // Удалить владельца
    public boolean delete(Integer id) {
        String sql = "DELETE FROM owners WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        return rowsAffected > 0;
    }

    // Проверить, существует ли владелец
    public boolean existsById(Integer id) {
        String sql = "SELECT COUNT(*) FROM owners WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}
