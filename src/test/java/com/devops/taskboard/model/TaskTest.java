package com.devops.taskboard.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TaskTest {

    @Test
    void noArgConstructor_defaultValues_fieldsAreNullAndDoneIsFalse() {
        // Arrange & Act
        Task task = new Task();

        // Assert
        assertThat(task.getId()).isNull();
        assertThat(task.getTitle()).isNull();
        assertThat(task.getDescription()).isNull();
        assertThat(task.isDone()).isFalse();
    }

    @Test
    void allArgsConstructor_validValues_storesEachField() {
        // Arrange & Act
        Task task = new Task(1L, "Deploy app", "Set up CI/CD", true);

        // Assert
        assertThat(task.getId()).isEqualTo(1L);
        assertThat(task.getTitle()).isEqualTo("Deploy app");
        assertThat(task.getDescription()).isEqualTo("Set up CI/CD");
        assertThat(task.isDone()).isTrue();
    }

    @Test
    void setters_updatedValues_gettersReturnNewState() {
        // Arrange
        Task task = new Task();

        // Act
        task.setId(42L);
        task.setTitle("Write tests");
        task.setDescription("Cover business logic");
        task.setDone(true);

        // Assert
        assertThat(task.getId()).isEqualTo(42L);
        assertThat(task.getTitle()).isEqualTo("Write tests");
        assertThat(task.getDescription()).isEqualTo("Cover business logic");
        assertThat(task.isDone()).isTrue();
    }
}
