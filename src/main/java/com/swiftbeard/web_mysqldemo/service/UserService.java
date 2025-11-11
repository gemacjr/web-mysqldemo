package com.swiftbeard.web_mysqldemo.service;

import com.swiftbeard.web_mysqldemo.dao.TodoDao;
import com.swiftbeard.web_mysqldemo.dao.UserDao;
import com.swiftbeard.web_mysqldemo.entity.Todo;
import com.swiftbeard.web_mysqldemo.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing User operations.
 * Provides business logic for CRUD operations on users.
 */
@Service
@Transactional
public class UserService {

    private final UserDao userDao;
    private final TodoDao todoDao;

    public UserService(UserDao userDao, TodoDao todoDao) {
        this.userDao = userDao;
        this.todoDao = todoDao;
    }

    /**
     * Retrieve all users.
     *
     * @return list of all users
     */
    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    /**
     * Retrieve a user by ID.
     *
     * @param id the user ID
     * @return Optional containing the user if found
     */
    public Optional<User> getUserById(Long id) {
        return userDao.findById(id);
    }

    /**
     * Retrieve a user by email.
     *
     * @param email the email address
     * @return Optional containing the user if found
     */
    public Optional<User> getUserByEmail(String email) {
        return userDao.findByEmail(email);
    }

    /**
     * Create a new user.
     *
     * @param user the user to create
     * @return the created user
     * @throws IllegalArgumentException if validation fails
     */
    public User createUser(User user) {
        // Validate required fields
        if (user.getFirstName() == null || user.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
        if (user.getLastName() == null || user.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be null or empty");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }

        // Validate email format
        if (!isValidEmail(user.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }

        // Check if email already exists
        if (userDao.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }

        return userDao.save(user);
    }

    /**
     * Update an existing user.
     *
     * @param id the user ID
     * @param userDetails the updated user details
     * @return the updated user
     * @throws IllegalArgumentException if user not found or validation fails
     */
    public User updateUser(Long id, User userDetails) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        if (userDetails.getFirstName() != null && !userDetails.getFirstName().trim().isEmpty()) {
            user.setFirstName(userDetails.getFirstName());
        }
        if (userDetails.getLastName() != null && !userDetails.getLastName().trim().isEmpty()) {
            user.setLastName(userDetails.getLastName());
        }
        if (userDetails.getEmail() != null && !userDetails.getEmail().trim().isEmpty()) {
            if (!isValidEmail(userDetails.getEmail())) {
                throw new IllegalArgumentException("Invalid email format");
            }
            // Check if new email already exists (excluding current user)
            Optional<User> existingUser = userDao.findByEmail(userDetails.getEmail());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(id)) {
                throw new IllegalArgumentException("Email already exists: " + userDetails.getEmail());
            }
            user.setEmail(userDetails.getEmail());
        }
        if (userDetails.getDepartment() != null) {
            user.setDepartment(userDetails.getDepartment());
        }

        return userDao.save(user);
    }

    /**
     * Delete a user by ID.
     *
     * @param id the user ID
     * @throws IllegalArgumentException if user not found
     */
    public void deleteUser(Long id) {
        if (!userDao.existsById(id)) {
            throw new IllegalArgumentException("User not found with id: " + id);
        }
        userDao.deleteById(id);
    }

    /**
     * Get users by department.
     *
     * @param department the department name
     * @return list of users in the department
     */
    public List<User> getUsersByDepartment(String department) {
        return userDao.findByDepartment(department);
    }

    /**
     * Get all todos for a specific user.
     *
     * @param userId the user ID
     * @return list of todos belonging to the user
     */
    public List<Todo> getUserTodos(Long userId) {
        // Verify user exists
        if (!userDao.existsById(userId)) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }
        return todoDao.findByUserId(userId);
    }

    /**
     * Get todos for a user filtered by completion status.
     *
     * @param userId the user ID
     * @param completed the completion status
     * @return list of todos matching the criteria
     */
    public List<Todo> getUserTodosByStatus(Long userId, Boolean completed) {
        // Verify user exists
        if (!userDao.existsById(userId)) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }
        return todoDao.findByUserIdAndCompleted(userId, completed);
    }

    /**
     * Simple email validation.
     *
     * @param email the email to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
}
