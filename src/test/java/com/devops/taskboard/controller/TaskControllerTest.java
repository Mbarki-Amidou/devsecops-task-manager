package com.devops.taskboard.controller;

import com.devops.taskboard.model.Task;
import com.devops.taskboard.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    @Test
    void getAll_whenTasksExist_returnsServiceResult() {
        // Arrange
        List<Task> tasks = List.of(new Task(1L, "Deploy app", "CI/CD", false));
        when(taskService.findAll()).thenReturn(tasks);

        // Act
        List<Task> result = taskController.getAll();

        // Assert
        assertThat(result).isEqualTo(tasks);
        verify(taskService).findAll();
    }

    @Test
    void stats_whenCalled_returnsServiceStats() {
        // Arrange
        Map<String, Object> stats = Map.of("total", 3L, "done", 1L, "pending", 2L);
        when(taskService.getStats()).thenReturn(stats);

        // Act
        Map<String, Object> result = taskController.stats();

        // Assert
        assertThat(result).isEqualTo(stats);
        verify(taskService).getStats();
    }

    @Test
    void getById_existingTask_returnsOkWithBody() {
        // Arrange
        Task task = new Task(1L, "Deploy app", "CI/CD", false);
        when(taskService.findById(1L)).thenReturn(Optional.of(task));

        // Act
        ResponseEntity<Task> response = taskController.getById(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(task);
    }

    @Test
    void getById_missingTask_returnsNotFound() {
        // Arrange
        when(taskService.findById(999L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Task> response = taskController.getById(999L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void create_validBody_returnsCreatedWithTrimmedFields() {
        // Arrange
        Map<String, String> body = Map.of(
                "title", "  Write tests  ",
                "description", "  Cover controller  "
        );
        Task created = new Task(4L, "Write tests", "Cover controller", false);
        when(taskService.create("Write tests", "Cover controller")).thenReturn(created);

        // Act
        ResponseEntity<Task> response = taskController.create(body);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(created);
        verify(taskService).create("Write tests", "Cover controller");
    }

    @Test
    void create_missingDescription_passesEmptyDescriptionToService() {
        // Arrange
        Map<String, String> body = Map.of("title", "Only title");
        Task created = new Task(4L, "Only title", "", false);
        when(taskService.create("Only title", "")).thenReturn(created);

        // Act
        ResponseEntity<Task> response = taskController.create(body);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(created);
        verify(taskService).create("Only title", "");
    }

    @Test
    void create_missingTitle_returnsBadRequestAndDoesNotCallService() {
        // Arrange
        Map<String, String> body = Map.of("description", "No title");

        // Act
        ResponseEntity<Task> response = taskController.create(body);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(taskService, never()).create(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void create_emptyTitle_returnsBadRequestAndDoesNotCallService() {
        // Arrange
        Map<String, String> body = Map.of("title", "", "description", "Empty title");

        // Act
        ResponseEntity<Task> response = taskController.create(body);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(taskService);
    }

    @Test
    void create_whitespaceOnlyTitle_returnsBadRequestAndDoesNotCallService() {
        // Arrange
        Map<String, String> body = Map.of("title", "   ", "description", "Whitespace title");

        // Act
        ResponseEntity<Task> response = taskController.create(body);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(taskService);
    }

    @Test
    void create_nullBody_throwsNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> taskController.create(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void create_nullTitleValue_throwsNullPointerException() {
        // Arrange
        Map<String, String> body = new java.util.HashMap<>();
        body.put("title", null);
        body.put("description", "Has null title");

        // Act & Assert
        assertThatThrownBy(() -> taskController.create(body))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void toggle_existingTask_returnsOkWithBody() {
        // Arrange
        Task toggled = new Task(1L, "Deploy app", "CI/CD", true);
        when(taskService.toggleDone(1L)).thenReturn(Optional.of(toggled));

        // Act
        ResponseEntity<Task> response = taskController.toggle(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(toggled);
    }

    @Test
    void toggle_missingTask_returnsNotFound() {
        // Arrange
        when(taskService.toggleDone(999L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Task> response = taskController.toggle(999L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void delete_existingTask_returnsNoContent() {
        // Arrange
        when(taskService.delete(1L)).thenReturn(true);

        // Act
        ResponseEntity<Void> response = taskController.delete(1L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();
    }

    @Test
    void delete_missingTask_returnsNotFound() {
        // Arrange
        when(taskService.delete(999L)).thenReturn(false);

        // Act
        ResponseEntity<Void> response = taskController.delete(999L);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }
}
