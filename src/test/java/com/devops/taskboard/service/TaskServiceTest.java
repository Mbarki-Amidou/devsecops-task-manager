package com.devops.taskboard.service;

import com.devops.taskboard.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService();
    }

    @Test
    void constructor_onCreation_seedsThreeUndoneTasks() {
        // Act
        List<Task> tasks = taskService.findAll();

        // Assert
        assertThat(tasks).hasSize(3);
        assertThat(taskService.findById(1L)).isPresent().get()
                .satisfies(task -> {
                    assertThat(task.getTitle()).isEqualTo("Deploy app");
                    assertThat(task.getDescription()).isEqualTo("Set up CI/CD pipeline and deploy to staging");
                    assertThat(task.isDone()).isFalse();
                });
        assertThat(taskService.findById(2L)).isPresent().get()
                .satisfies(task -> {
                    assertThat(task.getTitle()).isEqualTo("Write Dockerfile");
                    assertThat(task.getDescription()).isEqualTo("Containerize the Spring Boot application");
                    assertThat(task.isDone()).isFalse();
                });
        assertThat(taskService.findById(3L)).isPresent().get()
                .satisfies(task -> {
                    assertThat(task.getTitle()).isEqualTo("Add monitoring");
                    assertThat(task.getDescription()).isEqualTo("Configure health checks and logs");
                    assertThat(task.isDone()).isFalse();
                });
    }

    @Test
    void findAll_whenReturnedListIsModified_internalStoreUnchanged() {
        // Arrange
        List<Task> tasks = taskService.findAll();

        // Act
        tasks.clear();

        // Assert
        assertThat(taskService.findAll()).hasSize(3);
    }

    @Test
    void findById_existingIds_returnsMatchingTasks() {
        // Act & Assert
        assertThat(taskService.findById(1L)).isPresent();
        assertThat(taskService.findById(2L)).isPresent();
        assertThat(taskService.findById(3L)).isPresent();
    }

    @Test
    void findById_unknownIds_returnsEmpty() {
        // Act & Assert
        assertThat(taskService.findById(0L)).isEmpty();
        assertThat(taskService.findById(-1L)).isEmpty();
        assertThat(taskService.findById(999L)).isEmpty();
    }

    @Test
    void findById_nullId_throwsNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> taskService.findById(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void create_validTitleAndDescription_storesTaskWithNextIdAndDoneFalse() {
        // Act
        Task first = taskService.create("Write unit tests", "Cover service layer");
        Task second = taskService.create("Run pipeline", "Verify CI");

        // Assert
        assertThat(first.getId()).isEqualTo(4L);
        assertThat(first.getTitle()).isEqualTo("Write unit tests");
        assertThat(first.getDescription()).isEqualTo("Cover service layer");
        assertThat(first.isDone()).isFalse();

        assertThat(second.getId()).isEqualTo(5L);
        assertThat(taskService.findById(4L)).contains(first);
        assertThat(taskService.findAll()).hasSize(5);
    }

    @Test
    void create_emptyAndNullFields_storesValuesWithoutValidation() {
        // Act
        Task emptyTask = taskService.create("", "");
        Task nullTask = taskService.create(null, null);

        // Assert
        assertThat(emptyTask.getTitle()).isEmpty();
        assertThat(emptyTask.getDescription()).isEmpty();
        assertThat(nullTask.getTitle()).isNull();
        assertThat(nullTask.getDescription()).isNull();
        assertThat(taskService.findAll()).hasSize(5);
    }

    @Test
    void toggleDone_existingTask_flipsDoneState() {
        // Arrange
        Long id = 1L;
        assertThat(taskService.findById(id)).isPresent();
        assertThat(taskService.findById(id).get().isDone()).isFalse();

        // Act & Assert — capture each result before the next toggle (same mutable Task instance)
        Optional<Task> afterFirstToggle = taskService.toggleDone(id);
        assertThat(afterFirstToggle).isPresent();
        assertThat(afterFirstToggle.get().isDone()).isTrue();

        Optional<Task> afterSecondToggle = taskService.toggleDone(id);
        assertThat(afterSecondToggle).isPresent();
        assertThat(afterSecondToggle.get().isDone()).isFalse();
        assertThat(taskService.findById(id).get().isDone()).isFalse();
    }

    @Test
    void toggleDone_unknownId_returnsEmpty() {
        // Act & Assert
        assertThat(taskService.toggleDone(999L)).isEmpty();
    }

    @Test
    void toggleDone_nullId_throwsNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> taskService.toggleDone(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void delete_existingId_removesTaskAndReturnsTrue() {
        // Act
        boolean deleted = taskService.delete(1L);

        // Assert
        assertThat(deleted).isTrue();
        assertThat(taskService.findById(1L)).isEmpty();
        assertThat(taskService.findAll()).hasSize(2);
    }

    @Test
    void delete_missingIdOrSecondDelete_returnsFalse() {
        // Arrange
        taskService.delete(1L);

        // Act & Assert
        assertThat(taskService.delete(1L)).isFalse();
        assertThat(taskService.delete(999L)).isFalse();
    }

    @Test
    void delete_nullId_throwsNullPointerException() {
        // Act & Assert
        assertThatThrownBy(() -> taskService.delete(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void getStats_afterSeed_returnsThreePendingZeroDone() {
        // Act
        Map<String, Object> stats = taskService.getStats();

        // Assert
        assertThat(stats.get("total")).isEqualTo(3L);
        assertThat(stats.get("done")).isEqualTo(0L);
        assertThat(stats.get("pending")).isEqualTo(3L);
    }

    @Test
    void getStats_afterToggleCreateAndDelete_updatesCounts() {
        // Arrange & Act
        taskService.toggleDone(1L);
        taskService.create("New task", "Description");
        taskService.delete(2L);
        Map<String, Object> stats = taskService.getStats();

        // Assert: started with 3, +1 create, -1 delete => 3 total; 1 done, 2 pending
        assertThat(stats.get("total")).isEqualTo(3L);
        assertThat(stats.get("done")).isEqualTo(1L);
        assertThat(stats.get("pending")).isEqualTo(2L);
    }
}
