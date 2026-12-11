package com.growfin.taskmanager.repository;

import com.growfin.taskmanager.model.Task;
import com.growfin.taskmanager.model.TaskStatus;
import com.growfin.taskmanager.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:taskrepo;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.saveAndFlush(
                new User("Arun", "arun@example.com")
        );
    }

    @Test
    void shouldSaveAndFindTask() {
        Task task = new Task(
                "Learn Java",
                "Practice Java",
                TaskStatus.TODO,
                user,
                null,
                null
        );

        Task saved = taskRepository.saveAndFlush(task);

        assertNotNull(saved.getId());
        assertEquals(
                "Learn Java",
                taskRepository.findById(saved.getId()).orElseThrow().getTitle()
        );
    }

    @Test
    void shouldFindTasksByStatus() {
        taskRepository.saveAndFlush(
                new Task("Task 1", "Description",
                        TaskStatus.TODO, user, null, null)
        );

        taskRepository.saveAndFlush(
                new Task("Task 2", "Description",
                        TaskStatus.DONE, user, null, null)
        );

        List<Task> result =
                taskRepository.findByStatus(TaskStatus.TODO, Sort.by("id"));

        assertEquals(1, result.size());
        assertEquals(TaskStatus.TODO, result.getFirst().getStatus());
    }

    @Test
    void shouldFindTasksByUserId() {
        taskRepository.saveAndFlush(
                new Task("Task 1", "Description",
                        TaskStatus.TODO, user, null, null)
        );

        List<Task> result =
                taskRepository.findByUser_Id(user.getId(), Sort.by("id"));

        assertEquals(1, result.size());
        assertEquals(user.getId(), result.getFirst().getUser().getId());
    }

    @Test
    void shouldFindTasksByUserIdAndStatus() {
        taskRepository.saveAndFlush(
                new Task("Task 1", "Description",
                        TaskStatus.IN_PROGRESS, user, null, null)
        );

        taskRepository.saveAndFlush(
                new Task("Task 2", "Description",
                        TaskStatus.DONE, user, null, null)
        );

        List<Task> result =
                taskRepository.findByUser_IdAndStatus(
                        user.getId(),
                        TaskStatus.IN_PROGRESS,
                        Sort.by("id")
                );

        assertEquals(1, result.size());
        assertEquals(
                TaskStatus.IN_PROGRESS,
                result.getFirst().getStatus()
        );
    }

    @Test
    void shouldCountInProgressTasksForUser() {
        taskRepository.saveAndFlush(
                new Task("Task 1", "Description",
                        TaskStatus.IN_PROGRESS, user, null, null)
        );

        long count = taskRepository.countByUser_IdAndStatus(
                user.getId(),
                TaskStatus.IN_PROGRESS
        );

        assertEquals(1, count);
    }

    @Test
    void shouldReturnZeroWhenNoInProgressTasksExist() {
        long count = taskRepository.countByUser_IdAndStatus(
                user.getId(),
                TaskStatus.IN_PROGRESS
        );

        assertEquals(0, count);
    }

    @Test
    void shouldDeleteTask() {
        Task saved = taskRepository.saveAndFlush(
                new Task("Task 1", "Description",
                        TaskStatus.TODO, user, null, null)
        );

        taskRepository.delete(saved);
        taskRepository.flush();

        assertFalse(taskRepository.existsById(saved.getId()));
    }
}