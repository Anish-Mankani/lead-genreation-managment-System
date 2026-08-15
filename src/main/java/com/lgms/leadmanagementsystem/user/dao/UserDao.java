package com.lgms.leadmanagementsystem.user.dao;

import com.lgms.leadmanagementsystem.user.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findById(Long id) {
        List<User> results = jdbcTemplate.query(
                "SELECT id, name, email, password_hash, role, created_at, updated_at FROM users WHERE id = ?",
                USER_ROW_MAPPER,
                id
        );
        return results.stream().findFirst();
    }

    private static final RowMapper<User> USER_ROW_MAPPER = (rs, rowNum) -> new User(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password_hash"),
            User.Role.valueOf(rs.getString("role")),   // String -> enum
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    public Optional<User> findByEmail(String email) {
        List<User> results = jdbcTemplate.query(
                "SELECT id, name, email, password_hash, role, created_at, updated_at FROM users WHERE email = ?",
                USER_ROW_MAPPER,
                email
        );
        return results.stream().findFirst();
    }

    public User save(User user) {
        String sql = "INSERT INTO users (name, email, password_hash, role, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

        Long generatedId = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                user.getName(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole().name(),        // enum -> String
                user.getCreatedAt(),
                user.getUpdatedAt()
        );

        user.setId(generatedId);
        return user;
    }
    public List<User> findAll() {
        return jdbcTemplate.query(
                "SELECT id, name, email, password_hash, role, created_at, updated_at FROM users ORDER BY created_at DESC",
                USER_ROW_MAPPER
        );
    }
    public int updateRole(Long id, User.Role role) {
        return jdbcTemplate.update(
                "UPDATE users SET role = ?, updated_at = ? WHERE id = ?",
                role.name(), java.time.LocalDateTime.now(), id
        );
    }

    public int updatePassword(Long id, String newPasswordHash) {
        return jdbcTemplate.update(
                "UPDATE users SET password_hash = ?, updated_at = ? WHERE id = ?",
                newPasswordHash, java.time.LocalDateTime.now(), id
        );
    }

}