package com.ishant.profiledemo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Arrays;

/** Prints the active profile and database once at startup so it is visible in `docker compose logs`. */
@Component
public class StartupLogger implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);

    private final Environment environment;
    private final DataSource dataSource;

    public StartupLogger(Environment environment, DataSource dataSource) {
        this.environment = environment;
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection c = dataSource.getConnection()) {
            log.info("=== ACTIVE PROFILE(S): {} | DATABASE: {} {} | URL: {} ===",
                    Arrays.toString(environment.getActiveProfiles()),
                    c.getMetaData().getDatabaseProductName(),
                    c.getMetaData().getDatabaseProductVersion(),
                    c.getMetaData().getURL());
        }
    }
}
