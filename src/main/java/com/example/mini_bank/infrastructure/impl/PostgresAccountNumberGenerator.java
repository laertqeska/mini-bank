package com.example.mini_bank.infrastructure.impl;

import com.example.mini_bank.infrastructure.AccountNumberGenerator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class PostgresAccountNumberGenerator
        implements AccountNumberGenerator {

    private final JdbcTemplate jdbcTemplate;

    public PostgresAccountNumberGenerator(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public String generate() {
        Long number = jdbcTemplate.queryForObject(
                "SELECT nextval('account_number_seq')",
                Long.class
        );

        return String.format("%016d", number);
    }
}