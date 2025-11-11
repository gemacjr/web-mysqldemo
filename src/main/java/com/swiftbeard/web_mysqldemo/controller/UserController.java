package com.swiftbeard.web_mysqldemo.controller;

import com.swiftbeard.web_mysqldemo.entity.Todo;
import com.swiftbeard.web_mysqldemo.entity.User;
import com.swiftbeard.web_mysqldemo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for User CRUD operations.
 * Provides endpoints for managing users and their todos.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get all users.
     * GET /api/users
     *
     * @return list of all users
     */
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Get a user by ID.
     * GET /api/users/{id}
     *
     * @param id the user ID
     * @return the user if found, 404 otherwise
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new user.
     * POST /api/users
     *
     * @param user the user to create
     * @return the created user with 201 status
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        try {
            User createdUser = userService.createUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Update an existing user.
     * PUT /api/users/{id}
     *
     * @param id the user ID
     * @param userDetails the updated user details
     * @return the updated user
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            User updatedUser = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a user.
     * DELETE /api/users/{id}
     *
     * @param id the user ID
     * @return 204 No Content if successful
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get user by email.
     * GET /api/users/email/{email}
     *
     * @param email the email address
     * @return the user if found, 404 otherwise
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        return userService.getUserByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get users by department.
     * GET /api/users/department/{department}
     *
     * @param department the department name
     * @return list of users in the department
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<List<User>> getUsersByDepartment(@PathVariable String department) {
        List<User> users = userService.getUsersByDepartment(department);
        return ResponseEntity.ok(users);
    }

    /**
     * Get all todos for a user.
     * GET /api/users/{id}/todos
     *
     * @param id the user ID
     * @return list of todos belonging to the user
     */
    @GetMapping("/{id}/todos")
    public ResponseEntity<List<Todo>> getUserTodos(@PathVariable Long id) {
        try {
            List<Todo> todos = userService.getUserTodos(id);
            return ResponseEntity.ok(todos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get todos for a user filtered by completion status.
     * GET /api/users/{id}/todos/status/{completed}
     *
     * @param id the user ID
     * @param completed the completion status (true/false)
     * @return list of todos matching the criteria
     */
    @GetMapping("/{id}/todos/status/{completed}")
    public ResponseEntity<List<Todo>> getUserTodosByStatus(@PathVariable Long id, @PathVariable Boolean completed) {
        try {
            List<Todo> todos = userService.getUserTodosByStatus(id, completed);
            return ResponseEntity.ok(todos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
