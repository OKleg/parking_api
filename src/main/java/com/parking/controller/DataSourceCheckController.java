package com.parking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class DataSourceCheckController {

    @Autowired
    private DataSource dataSource;  // Spring внедряет автоматически созданный DataSource

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/check/datasource")
    public Map<String, Object> checkDataSource() throws SQLException {
        Map<String, Object> result = new HashMap<>();

        // Проверка DataSource
        try (Connection connection = dataSource.getConnection()) {
            result.put("dataSourceClass", dataSource.getClass().getName());
            result.put("connectionValid", connection.isValid(2));  // 2 секунды
            result.put("connectionUrl", connection.getMetaData().getURL());
            result.put("databaseProduct", connection.getMetaData().getDatabaseProductName());
        }

        // Проверка JdbcTemplate
        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public'",
                Integer.class
        );
        result.put("tableCountInPublicSchema", tableCount);

        return result;
    }
}