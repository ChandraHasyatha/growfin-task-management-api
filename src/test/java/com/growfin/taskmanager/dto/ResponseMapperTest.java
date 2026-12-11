
package com.growfin.taskmanager.dto;

import com.growfin.taskmanager.model.Task;
import com.growfin.taskmanager.model.TaskStatus;
import com.growfin.taskmanager.model.User;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class ResponseMapperTest {

    @Test
    void shouldConvertUserEntityToUserResponse() {
        User user = new User(
                "Arun",
                "arun@example.com"
        );

        user.setId(1);

        UserResponse response = UserResponse.from(user);

        assertEquals(1, response.id());
        assertEquals("Arun", response.name());
        assertEquals("arun@example.com", response.email());
    }

    @Test
    void shouldConvertTaskEntityToTaskResponse() {
        User user = new User(
                "Arun",
                "arun@example.com"
        );

        user.setId(1);

        LocalDate dueDate = LocalDate.of(2027, 1, 10);
        LocalTime dueTime = LocalTime.of(14, 30);

        Task task = new Task(
                "Learn Java",
                "Practice Java",
                TaskStatus.IN_PROGRESS,
                user,
                dueDate,
                dueTime
        );

        task.setId(10);

        TaskResponse response = TaskResponse.from(task);

        assertEquals(10, response.id());
        assertEquals("Learn Java", response.title());
        assertEquals("Practice Java", response.description());
        assertEquals(TaskStatus.IN_PROGRESS, response.status());
        assertEquals(1, response.userId());
        assertEquals(dueDate, response.dueDate());
        assertEquals(dueTime, response.dueTime());
    }

    @Test
    void shouldMapOptionalTaskFieldsAsNull() {
        User user = new User(
                "Arun",
                "arun@example.com"
        );

        user.setId(1);

        Task task = new Task(
                "Learn Java",
                null,
                TaskStatus.TODO,
                user,
                null,
                null
        );

        task.setId(2);

        TaskResponse response = TaskResponse.from(task);

        assertNull(response.description());
        assertNull(response.dueDate());
        assertNull(response.dueTime());
    }
}
