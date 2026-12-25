package com.ishant.profiledemo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reports the active Spring profile(s) and the database the app is REALLY connected to
 * (read from the live JDBC connection, not from the config file).
 * Used to verify that the right database is used for each profile.
 */
@RestController
@RequestMapping("/api/info")
public class InfoController {

    private final Environment environment;
    private final DataSource dataSource;
    private final String environmentLabel;

    public InfoController(Environment environment, DataSource dataSource,
                          @Value("${app.environment-label}") String environmentLabel) {
        this.environment = environment;
        this.dataSource = dataSource;
        this.environmentLabel = environmentLabel;
    }

    @GetMapping
    public Map<String, Object> info() throws SQLException {
        String[] active = environment.getActiveProfiles().length > 0
                ? environment.getActiveProfiles()
                : environment.getDefaultProfiles();

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("environmentLabel", environmentLabel);
        body.put("activeProfiles", active);
        try (Connection c = dataSource.getConnection()) {
            DatabaseMetaData md = c.getMetaData();
            body.put("database", md.getDatabaseProductName());
            body.put("databaseVersion", md.getDatabaseProductVersion());
            body.put("jdbcUrl", md.getURL());
        }
        return body;
    }
}
