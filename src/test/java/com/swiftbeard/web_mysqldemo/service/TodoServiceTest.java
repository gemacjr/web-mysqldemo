package com.swiftbeard.web_mysqldemo.service;

import com.swiftbeard.web_mysqldemo.dao.TodoDao;
import com.swiftbeard.web_mysqldemo.entity.Todo;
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
 * Unit tests for TodoService.
 */
@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoDao todoDao;

    @InjectMocks
    private TodoService todoService;

    private Todo testTodo;

    @BeforeEach
    void setUp() {
        testTodo = new Todo("Test Todo", "Test Description");
        testTodo.setId(1L);
    }

    @Test
    void getAllTodos_ShouldReturnAllTodos() {
        // Arrange
        List<Todo> expectedTodos = Arrays.asList(testTodo, new Todo("Todo 2", "Description 2"));
        when(todoDao.findAll()).thenReturn(expectedTodos);

        // Act
        List<Todo> actualTodos = todoService.getAllTodos();

        // Assert
        assertEquals(2, actualTodos.size());
        verify(todoDao, times(1)).findAll();
    }

    @Test
    void getTodoById_WhenTodoExists_ShouldReturnTodo() {
        // Arrange
        when(todoDao.findById(1L)).thenReturn(Optional.of(testTodo));

        // Act
        Optional<Todo> result = todoService.getTodoById(1L);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Test Todo", result.get().getTitle());
        verify(todoDao, times(1)).findById(1L);
    }

    @Test
    void getTodoById_WhenTodoNotExists_ShouldReturnEmpty() {
        // Arrange
        when(todoDao.findById(999L)).thenReturn(Optional.empty());

        // Act
        Optional<Todo> result = todoService.getTodoById(999L);

        // Assert
        assertFalse(result.isPresent());
        verify(todoDao, times(1)).findById(999L);
    }

    @Test
    void createTodo_WithValidData_ShouldCreateTodo() {
        // Arrange
        when(todoDao.save(any(Todo.class))).thenReturn(testTodo);

        // Act
        Todo result = todoService.createTodo(testTodo);

        // Assert
        assertNotNull(result);
        assertEquals("Test Todo", result.getTitle());
        verify(todoDao, times(1)).save(testTodo);
    }

    @Test
    void createTodo_WithNullTitle_ShouldThrowException() {
        // Arrange
        Todo invalidTodo = new Todo(null, "Description");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> todoService.createTodo(invalidTodo));
        verify(todoDao, never()).save(any());
    }

    @Test
    void createTodo_WithEmptyTitle_ShouldThrowException() {
        // Arrange
        Todo invalidTodo = new Todo("   ", "Description");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> todoService.createTodo(invalidTodo));
        verify(todoDao, never()).save(any());
    }

    @Test
    void updateTodo_WhenTodoExists_ShouldUpdateTodo() {
        // Arrange
        Todo updatedDetails = new Todo("Updated Title", "Updated Description");
        updatedDetails.setCompleted(true);
        when(todoDao.findById(1L)).thenReturn(Optional.of(testTodo));
        when(todoDao.save(any(Todo.class))).thenReturn(testTodo);

        // Act
        Todo result = todoService.updateTodo(1L, updatedDetails);

        // Assert
        assertNotNull(result);
        verify(todoDao, times(1)).findById(1L);
        verify(todoDao, times(1)).save(testTodo);
    }

    @Test
    void updateTodo_WhenTodoNotExists_ShouldThrowException() {
        // Arrange
        Todo updatedDetails = new Todo("Updated Title", "Updated Description");
        when(todoDao.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> todoService.updateTodo(999L, updatedDetails));
        verify(todoDao, times(1)).findById(999L);
        verify(todoDao, never()).save(any());
    }

    @Test
    void deleteTodo_WhenTodoExists_ShouldDeleteTodo() {
        // Arrange
        when(todoDao.existsById(1L)).thenReturn(true);

        // Act
        todoService.deleteTodo(1L);

        // Assert
        verify(todoDao, times(1)).existsById(1L);
        verify(todoDao, times(1)).deleteById(1L);
    }

    @Test
    void deleteTodo_WhenTodoNotExists_ShouldThrowException() {
        // Arrange
        when(todoDao.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> todoService.deleteTodo(999L));
        verify(todoDao, times(1)).existsById(999L);
        verify(todoDao, never()).deleteById(any());
    }

    @Test
    void toggleTodoCompletion_ShouldToggleStatus() {
        // Arrange
        testTodo.setCompleted(false);
        when(todoDao.findById(1L)).thenReturn(Optional.of(testTodo));
        when(todoDao.save(any(Todo.class))).thenReturn(testTodo);

        // Act
        Todo result = todoService.toggleTodoCompletion(1L);

        // Assert
        assertTrue(testTodo.getCompleted());
        verify(todoDao, times(1)).findById(1L);
        verify(todoDao, times(1)).save(testTodo);
    }

    @Test
    void getTodosByStatus_ShouldReturnFilteredTodos() {
        // Arrange
        List<Todo> completedTodos = Arrays.asList(testTodo);
        when(todoDao.findByCompleted(true)).thenReturn(completedTodos);

        // Act
        List<Todo> result = todoService.getTodosByStatus(true);

        // Assert
        assertEquals(1, result.size());
        verify(todoDao, times(1)).findByCompleted(true);
    }

    @Test
    void searchTodosByTitle_ShouldReturnMatchingTodos() {
        // Arrange
        List<Todo> matchingTodos = Arrays.asList(testTodo);
        when(todoDao.findByTitleContainingIgnoreCase("Test")).thenReturn(matchingTodos);

        // Act
        List<Todo> result = todoService.searchTodosByTitle("Test");

        // Assert
        assertEquals(1, result.size());
        verify(todoDao, times(1)).findByTitleContainingIgnoreCase("Test");
    }
}
