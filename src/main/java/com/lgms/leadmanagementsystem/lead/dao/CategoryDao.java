package com.lgms.leadmanagementsystem.lead.dao;

import com.lgms.leadmanagementsystem.lead.model.Category;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryDao {

    private final JdbcTemplate jdbcTemplate;

    public CategoryDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByName(String name) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM categories WHERE name = ?",
                Integer.class,
                name
        );
        return count != null && count > 0;
    }

    private static final RowMapper<Category> CATEGORY_ROW_MAPPER = (rs, rowNum) -> new Category(
            rs.getLong("id"),
            rs.getString("name")
    );

    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT id, name FROM categories ORDER BY name", CATEGORY_ROW_MAPPER);
    }

    public Optional<Category> findById(Long id) {
        List<Category> results = jdbcTemplate.query(
                "SELECT id, name FROM categories WHERE id = ?",
                CATEGORY_ROW_MAPPER,
                id
        );
        return results.stream().findFirst();
    }

    public Category save(Category category) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO categories (name) VALUES (?)",
                    new String[]{"id"}
            );
            ps.setString(1, category.getName());
            return ps;
        }, keyHolder);

        category.setId(keyHolder.getKey().longValue());
        return category;
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM categories WHERE id = ?", id);
    }
}