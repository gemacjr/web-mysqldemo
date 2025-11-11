package com.swiftbeard.web_mysqldemo.service;

import com.swiftbeard.web_mysqldemo.dao.TodoDao;
import com.swiftbeard.web_mysqldemo.dao.UserDao;
import com.swiftbeard.web_mysqldemo.entity.Todo;
import com.swiftbeard.web_mysqldemo.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserService.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDao;

    @Mock
    private TodoDao todoDao;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("John", "Doe", "john.doe@example.com", "Engineering");
        testUser.setId(1L);
    }

    @Test
    void getAllUsers_ShouldReturnAllUsers() {
        // Arrange
        List<User> expectedUsers = Arrays.asList(testUser, new User("Jane", "Smith", "jane@example.com", "Marketing"));
        when(userDao.findAll()).thenReturn(expectedUsers);

        // Act
        List<User> actualUsers = userService.getAllUsers();

        // Assert
        assertEquals(2, actualUsers.size());
        verify(userDao, times(1)).findAll();
    }

    @Test
    void getUserById_WhenUserExists_ShouldReturnUser() {
        // Arrange
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));

        // Act
        Optional<User> result = userService.getUserById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("John", result.get().getFirstName());
        verify(userDao, times(1)).findById(1L);
    }

    @Test
    void getUserById_WhenUserNotExists_ShouldReturnEmpty() {
        // Arrange
        when(userDao.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUserById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(userDao, times(1)).findById(999L);
    }

    @Test
    void createUser_WithValidData_ShouldCreateUser() {
        // Arrange
        when(userDao.existsByEmail(testUser.getEmail())).thenReturn(false);
        when(userDao.save(any(User.class))).thenReturn(testUser);

        // Act
        User result = userService.createUser(testUser);

        // Assert
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(userDao, times(1)).existsByEmail(testUser.getEmail());
        verify(userDao, times(1)).save(testUser);
    }

    @Test
    void createUser_WithNullFirstName_ShouldThrowException() {
        // Arrange
        User invalidUser = new User(null, "Doe", "test@example.com", "Eng");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.createUser(invalidUser));
        verify(userDao, never()).save(any());
    }

    @Test
    void createUser_WithEmptyLastName_ShouldThrowException() {
        // Arrange
        User invalidUser = new User("John", "   ", "test@example.com", "Eng");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.createUser(invalidUser));
        verify(userDao, never()).save(any());
    }

    @Test
    void createUser_WithInvalidEmail_ShouldThrowException() {
        // Arrange
        User invalidUser = new User("John", "Doe", "invalid-email", "Eng");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.createUser(invalidUser));
        verify(userDao, never()).save(any());
    }

    @Test
    void createUser_WithDuplicateEmail_ShouldThrowException() {
        // Arrange
        when(userDao.existsByEmail(testUser.getEmail())).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.createUser(testUser));
        verify(userDao, times(1)).existsByEmail(testUser.getEmail());
        verify(userDao, never()).save(any());
    }

    @Test
    void updateUser_WhenUserExists_ShouldUpdateUser() {
        // Arrange
        User updatedDetails = new User("John", "Updated", "john@example.com", "Sales");
        when(userDao.findById(1L)).thenReturn(Optional.of(testUser));
        when(userDao.save(any(User.class))).thenReturn(testUser);

        // Act
        User result = userService.updateUser(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        verify(userDao, times(1)).findById(1L);
        verify(userDao, times(1)).save(testUser);
    }

    @Test
    void updateUser_WhenUserNotExists_ShouldThrowException() {
        // Arrange
        User updatedDetails = new User("John", "Updated", "john@example.com", "Sales");
        when(userDao.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(999L, updatedDetails));
        verify(userDao, times(1)).findById(999L);
        verify(userDao, never()).save(any());
    }

    @Test
    void deleteUser_WhenUserExists_ShouldDeleteUser() {
        // Arrange
        when(userDao.existsById(1L)).thenReturn(true);

        // Act
        userService.deleteUser(1L);

        // Assert
        verify(userDao, times(1)).existsById(1L);
        verify(userDao, times(1)).deleteById(1L);
    }

    @Test
    void deleteUser_WhenUserNotExists_ShouldThrowException() {
        // Arrange
        when(userDao.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(999L));
        verify(userDao, times(1)).existsById(999L);
        verify(userDao, never()).deleteById(any());
    }

    @Test
    void getUsersByDepartment_ShouldReturnFilteredUsers() {
        // Arrange
        List<User> engUsers = Arrays.asList(testUser);
        when(userDao.findByDepartment("Engineering")).thenReturn(engUsers);

        // Act
        List<User> result = userService.getUsersByDepartment("Engineering");

        // Assert
        assertEquals(1, result.size());
        verify(userDao, times(1)).findByDepartment("Engineering");
    }

    @Test
    void getUserTodos_WhenUserExists_ShouldReturnTodos() {
        // Arrange
        List<Todo> todos = Arrays.asList(new Todo("Test", "Description", 1L));
        when(userDao.existsById(1L)).thenReturn(true);
        when(todoDao.findByUserId(1L)).thenReturn(todos);

        // Act
        List<Todo> result = userService.getUserTodos(1L);

        // Assert
        assertEquals(1, result.size());
        verify(userDao, times(1)).existsById(1L);
        verify(todoDao, times(1)).findByUserId(1L);
    }

    @Test
    void getUserTodos_WhenUserNotExists_ShouldThrowException() {
        // Arrange
        when(userDao.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> userService.getUserTodos(999L));
        verify(userDao, times(1)).existsById(999L);
        verify(todoDao, never()).findByUserId(any());
    }
}
