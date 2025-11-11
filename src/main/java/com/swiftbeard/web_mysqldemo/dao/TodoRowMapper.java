package com.swiftbeard.web_mysqldemo.dao;

import com.swiftbeard.web_mysqldemo.entity.Todo;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * RowMapper for mapping Todo result sets from database queries.
 */
public class TodoRowMapper implements RowMapper<Todo> {

    @Override
    public Todo mapRow(ResultSet rs, int rowNum) throws SQLException {
        Todo todo = new Todo();
        todo.setId(rs.getLong("id"));
        todo.setTitle(rs.getString("title"));
        todo.setDescription(rs.getString("description"));
        todo.setCompleted(rs.getBoolean("completed"));

        Long userId = rs.getLong("user_id");
        if (!rs.wasNull()) {
            todo.setUserId(userId);
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            todo.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            todo.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return todo;
    }
}
