package com.swiftbeard.web_mysqldemo.dao;

import com.swiftbeard.web_mysqldemo.entity.Todo;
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
 * Data Access Object for Todo entity using JdbcTemplate.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public class TodoDao {

    private final JdbcTemplate jdbcTemplate;
    private final TodoRowMapper todoRowMapper;

    public TodoDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.todoRowMapper = new TodoRowMapper();
    }

    /**
     * Find all todos.
     *
     * @return list of all todos
     */
    public List<Todo> findAll() {
        String sql = "SELECT id, title, description, completed, user_id, created_at, updated_at FROM todos";
        return jdbcTemplate.query(sql, todoRowMapper);
    }

    /**
     * Find a todo by ID.
     *
     * @param id the todo ID
     * @return Optional containing the todo if found
     */
    public Optional<Todo> findById(Long id) {
        String sql = "SELECT id, title, description, completed, user_id, created_at, updated_at FROM todos WHERE id = ?";
        List<Todo> todos = jdbcTemplate.query(sql, todoRowMapper, id);
        return todos.isEmpty() ? Optional.empty() : Optional.of(todos.get(0));
    }

    /**
     * Save a new todo.
     *
     * @param todo the todo to save
     * @return the saved todo with generated ID
     */
    public Todo save(Todo todo) {
        if (todo.getId() == null) {
            return insert(todo);
        } else {
            return update(todo);
        }
    }

    /**
     * Insert a new todo.
     *
     * @param todo the todo to insert
     * @return the inserted todo with generated ID
     */
    private Todo insert(Todo todo) {
        String sql = "INSERT INTO todos (title, description, completed, user_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime now = LocalDateTime.now();
        todo.setCreatedAt(now);
        todo.setUpdatedAt(now);

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, todo.getTitle());
            ps.setString(2, todo.getDescription());
            ps.setBoolean(3, todo.getCompleted());
            if (todo.getUserId() != null) {
                ps.setLong(4, todo.getUserId());
            } else {
                ps.setNull(4, java.sql.Types.BIGINT);
            }
            ps.setTimestamp(5, Timestamp.valueOf(todo.getCreatedAt()));
            ps.setTimestamp(6, Timestamp.valueOf(todo.getUpdatedAt()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            todo.setId(key.longValue());
        }

        return todo;
    }

    /**
     * Update an existing todo.
     *
     * @param todo the todo to update
     * @return the updated todo
     */
    private Todo update(Todo todo) {
        String sql = "UPDATE todos SET title = ?, description = ?, completed = ?, user_id = ?, updated_at = ? WHERE id = ?";

        todo.setUpdatedAt(LocalDateTime.now());

        jdbcTemplate.update(sql,
                todo.getTitle(),
                todo.getDescription(),
                todo.getCompleted(),
                todo.getUserId(),
                Timestamp.valueOf(todo.getUpdatedAt()),
                todo.getId());

        return todo;
    }

    /**
     * Delete a todo by ID.
     *
     * @param id the todo ID
     */
    public void deleteById(Long id) {
        String sql = "DELETE FROM todos WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    /**
     * Check if a todo exists by ID.
     *
     * @param id the todo ID
     * @return true if exists, false otherwise
     */
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM todos WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    /**
     * Find todos by completion status.
     *
     * @param completed the completion status
     * @return list of todos matching the status
     */
    public List<Todo> findByCompleted(Boolean completed) {
        String sql = "SELECT id, title, description, completed, user_id, created_at, updated_at FROM todos WHERE completed = ?";
        return jdbcTemplate.query(sql, todoRowMapper, completed);
    }

    /**
     * Find todos by title containing the search term (case-insensitive).
     *
     * @param title the search term
     * @return list of matching todos
     */
    public List<Todo> findByTitleContainingIgnoreCase(String title) {
        String sql = "SELECT id, title, description, completed, user_id, created_at, updated_at FROM todos WHERE LOWER(title) LIKE LOWER(?)";
        return jdbcTemplate.query(sql, todoRowMapper, "%" + title + "%");
    }

    /**
     * Find all todos for a specific user.
     *
     * @param userId the user ID
     * @return list of todos belonging to the user
     */
    public List<Todo> findByUserId(Long userId) {
        String sql = "SELECT id, title, description, completed, user_id, created_at, updated_at FROM todos WHERE user_id = ?";
        return jdbcTemplate.query(sql, todoRowMapper, userId);
    }

    /**
     * Find todos by user ID and completion status.
     *
     * @param userId the user ID
     * @param completed the completion status
     * @return list of todos matching the criteria
     */
    public List<Todo> findByUserIdAndCompleted(Long userId, Boolean completed) {
        String sql = "SELECT id, title, description, completed, user_id, created_at, updated_at FROM todos WHERE user_id = ? AND completed = ?";
        return jdbcTemplate.query(sql, todoRowMapper, userId, completed);
    }
}
