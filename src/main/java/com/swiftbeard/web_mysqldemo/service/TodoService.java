package com.swiftbeard.web_mysqldemo.service;

import com.swiftbeard.web_mysqldemo.dao.TodoDao;
import com.swiftbeard.web_mysqldemo.entity.Todo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing Todo operations.
 * Provides business logic for CRUD operations on todos.
 */
@Service
@Transactional
public class TodoService {

    private final TodoDao todoDao;

    public TodoService(TodoDao todoDao) {
        this.todoDao = todoDao;
    }

    /**
     * Retrieve all todos.
     *
     * @return list of all todos
     */
    public List<Todo> getAllTodos() {
        return todoDao.findAll();
    }

    /**
     * Retrieve a todo by ID.
     *
     * @param id the todo ID
     * @return Optional containing the todo if found
     */
    public Optional<Todo> getTodoById(Long id) {
        return todoDao.findById(id);
    }

    /**
     * Create a new todo.
     *
     * @param todo the todo to create
     * @return the created todo
     * @throws IllegalArgumentException if title is null or empty
     */
    public Todo createTodo(Todo todo) {
        if (todo.getTitle() == null || todo.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Todo title cannot be null or empty");
        }
        return todoDao.save(todo);
    }

    /**
     * Update an existing todo.
     *
     * @param id the todo ID
     * @param todoDetails the updated todo details
     * @return the updated todo
     * @throws IllegalArgumentException if todo not found or title is invalid
     */
    public Todo updateTodo(Long id, Todo todoDetails) {
        Todo todo = todoDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));

        if (todoDetails.getTitle() != null && !todoDetails.getTitle().trim().isEmpty()) {
            todo.setTitle(todoDetails.getTitle());
        }
        if (todoDetails.getDescription() != null) {
            todo.setDescription(todoDetails.getDescription());
        }
        if (todoDetails.getCompleted() != null) {
            todo.setCompleted(todoDetails.getCompleted());
        }

        return todoDao.save(todo);
    }

    /**
     * Delete a todo by ID.
     *
     * @param id the todo ID
     * @throws IllegalArgumentException if todo not found
     */
    public void deleteTodo(Long id) {
        if (!todoDao.existsById(id)) {
            throw new IllegalArgumentException("Todo not found with id: " + id);
        }
        todoDao.deleteById(id);
    }

    /**
     * Toggle the completion status of a todo.
     *
     * @param id the todo ID
     * @return the updated todo
     * @throws IllegalArgumentException if todo not found
     */
    public Todo toggleTodoCompletion(Long id) {
        Todo todo = todoDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found with id: " + id));
        todo.setCompleted(!todo.getCompleted());
        return todoDao.save(todo);
    }

    /**
     * Find todos by completion status.
     *
     * @param completed the completion status
     * @return list of todos matching the status
     */
    public List<Todo> getTodosByStatus(Boolean completed) {
        return todoDao.findByCompleted(completed);
    }

    /**
     * Search todos by title.
     *
     * @param title the search term
     * @return list of matching todos
     */
    public List<Todo> searchTodosByTitle(String title) {
        return todoDao.findByTitleContainingIgnoreCase(title);
    }
}
