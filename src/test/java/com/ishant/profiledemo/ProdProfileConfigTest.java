package com.ishant.profiledemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Loads ONLY the configuration files for the "prod" profile (no database connection is opened)
 * and checks that prod points at MySQL and has the dev tools switched off.
 */
@SpringJUnitConfig(classes = ProdProfileConfigTest.EmptyConfig.class,
                   initializers = ConfigDataApplicationContextInitializer.class)
@ActiveProfiles("prod")
@TestPropertySource(properties = {"DB_PASSWORD=test-secret", "DB_HOST=db.example.com"})
class ProdProfileConfigTest {

    @Configuration
    static class EmptyConfig {
    }

    @Autowired
    private Environment env;

    @Test
    void prodUsesMySql_withHostFromEnvironmentVariable() {
        assertThat(env.getProperty("spring.datasource.url"))
                .startsWith("jdbc:mysql://db.example.com:3306/notesdb");
        assertThat(env.getProperty("spring.datasource.password")).isEqualTo("test-secret");
    }

    @Test
    void prodDisablesDevTools() {
        assertThat(env.getProperty("spring.h2.console.enabled")).isEqualTo("false");
        assertThat(env.getProperty("spring.jpa.show-sql")).isEqualTo("false");
        assertThat(env.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("update");
        assertThat(env.getProperty("app.environment-label")).isEqualTo("PRODUCTION");
    }
}
