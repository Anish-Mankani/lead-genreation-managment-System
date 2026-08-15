package com.lgms.leadmanagementsystem.lead.dao;

import com.lgms.leadmanagementsystem.lead.model.Country;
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
public class CountryDao {

    private final JdbcTemplate jdbcTemplate;

    public CountryDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByName(String name) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM countries WHERE name = ?",
                Integer.class,
                name
        );
        return count != null && count > 0;
    }

    public boolean existsByCode(String code) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM countries WHERE code = ?",
                Integer.class,
                code
        );
        return count != null && count > 0;
    }

    private static final RowMapper<Country> COUNTRY_ROW_MAPPER = (rs, rowNum) -> new Country(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("code")
    );

    public List<Country> findAll() {
        return jdbcTemplate.query("SELECT id, name, code FROM countries ORDER BY name", COUNTRY_ROW_MAPPER);
    }

    public Optional<Country> findById(Long id) {
        List<Country> results = jdbcTemplate.query(
                "SELECT id, name, code FROM countries WHERE id = ?",
                COUNTRY_ROW_MAPPER,
                id
        );
        return results.stream().findFirst();
    }

    public Country save(Country country) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO countries (name, code) VALUES (?, ?)",
                    new String[]{"id"}
            );
            ps.setString(1, country.getName());
            ps.setString(2, country.getCode());
            return ps;
        }, keyHolder);

        country.setId(keyHolder.getKey().longValue());
        return country;
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM countries WHERE id = ?", id);
    }
}