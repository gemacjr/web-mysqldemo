package com.swiftbeard.web_mysqldemo.dao;

import com.swiftbeard.web_mysqldemo.entity.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for User entity using JdbcTemplate.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;
    private final UserRowMapper userRowMapper;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRowMapper = new UserRowMapper();
    }

    /**
     * Find all users.
     *
     * @return list of all users
     */
    public List<User> findAll() {
        String sql = "SELECT id, first_name, last_name, email, department, created_at, updated_at FROM users";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    /**
     * Find a user by ID.
     *
     * @param id the user ID
     * @return Optional containing the user if found
     */
    public Optional<User> findById(Long id) {
        String sql = "SELECT id, first_name, last_name, email, department, created_at, updated_at FROM users WHERE id = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, id);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    /**
     * Find a user by email.
     *
     * @param email the email address
     * @return Optional containing the user if found
     */
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT id, first_name, last_name, email, department, created_at, updated_at FROM users WHERE email = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, email);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    /**
     * Save a new user or update existing.
     *
     * @param user the user to save
     * @return the saved user with generated ID
     */
    public User save(User user) {
        if (user.getId() == null) {
            return insert(user);
        } else {
            return update(user);
        }
    }

    /**
     * Insert a new user.
     *
     * @param user the user to insert
     * @return the inserted user with generated ID
     */
    private User insert(User user) {
        String sql = "INSERT INTO users (first_name, last_name, email, department, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getDepartment());
            ps.setTimestamp(5, Timestamp.valueOf(user.getCreatedAt()));
            ps.setTimestamp(6, Timestamp.valueOf(user.getUpdatedAt()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            user.setId(key.longValue());
        }

        return user;
    }

    /**
     * Update an existing user.
     *
     * @param user the user to update
     * @return the updated user
     */
    private User update(User user) {
        String sql = "UPDATE users SET first_name = ?, last_name = ?, email = ?, department = ?, updated_at = ? WHERE id = ?";

        user.setUpdatedAt(LocalDateTime.now());

        jdbcTemplate.update(sql,
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getDepartment(),
                Timestamp.valueOf(user.getUpdatedAt()),
                user.getId());

        return user;
    }

    /**
     * Delete a user by ID.
     *
     * @param id the user ID
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    /**
     * Check if a user exists by ID.
     *
     * @param id the user ID
     * @return true if exists, false otherwise
     */
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM users WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    /**
     * Check if an email already exists.
     *
     * @param email the email to check
     * @return true if exists, false otherwise
     */
    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    /**
     * Find users by department.
     *
     * @param department the department name
     * @return list of users in the department
     */
    public List<User> findByDepartment(String department) {
        String sql = "SELECT id, first_name, last_name, email, department, created_at, updated_at FROM users WHERE department = ?";
        return jdbcTemplate.query(sql, userRowMapper, department);
    }
}
