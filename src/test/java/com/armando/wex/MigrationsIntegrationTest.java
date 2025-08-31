package com.armando.wex;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
class MigrationsIntegrationTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void schema_ok_exchangeRates_and_purchases() {
        Integer one = jdbc.queryForObject(
                "select count(*) from information_schema.tables where table_name = 'EXCHANGE_RATES'", Integer.class);
        assertNotNull(one); assertTrue(one >= 1);

        Integer two = jdbc.queryForObject(
                "select count(*) from information_schema.tables where table_name = 'PURCHASES'", Integer.class);
        assertNotNull(two); assertTrue(two >= 1);

    }

    @Test
    void seed_ok() {
        Integer cnt = jdbc.queryForObject(
                "select count(*) from exchange_rates where description = 'Brazil-Real'",
                Integer.class);
        assertNotNull(cnt);
        assertEquals(1, cnt);
    }
}
