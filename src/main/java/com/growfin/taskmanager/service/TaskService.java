package com.growfin.taskmanager.service;
import com.growfin.taskmanager.dto.*;
import com.growfin.taskmanager.exception.ResourceNotFoundException;
import com.growfin.taskmanager.model.*;
import com.growfin.taskmanager.repository.*;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }
    // 1. Create a new task
    public TaskResponse createTask(TaskRequest request) {
        ensureUserExists(request.userId());

        TaskStatus status = request.status() != null
                ? request.status()
                : TaskStatus.TODO;

        Task task = new Task(
                null,
                request.title().trim(),
                request.description(),
                status,
                request.userId()
        );
        return TaskResponse.from(taskRepository.save(task));
    }
    // 2. Get all tasks
    public List<TaskResponse> getAllTasks() {
        return toSortedResponses(taskRepository.findAll());
    }
    // 3. Get task by ID
    public TaskResponse getTaskById(Long id) {
        return TaskResponse.from(findTaskOrThrow(id));
    }
    // 4. Update task details
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTaskOrThrow(id);
        ensureUserExists(request.userId());
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        task.setUserId(request.userId());
        return TaskResponse.from(taskRepository.save(task));
    }
    // 5. Update only task status
    public TaskResponse updateTaskStatus(Long id, TaskStatus status) {
        Task task = findTaskOrThrow(id);
        task.setStatus(status);
        return TaskResponse.from(taskRepository.save(task));
    }
    // 6. Delete task
    public void deleteTask(Long id) {
        findTaskOrThrow(id);
        taskRepository.deleteById(id);
    }
    // 7. Search tasks by status and/or user ID
    public List<TaskResponse> searchTasks(TaskStatus status, Long userId) {
        List<Task> result;
        if (userId != null) {
            ensureUserExists(userId);
            result = taskRepository.findByUserId(userId);
            if (status != null) {
                result = result.stream()
                        .filter(task -> task.getStatus() == status)
                        .toList();
            }
        } else if (status != null) {
            result = taskRepository.findByStatus(status);

        } else {
            result = taskRepository.findAll();
        }
        return toSortedResponses(result);
    }
    // 8. Find task or throw exception
    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task", id));
    }
    // 9. Check whether user exists
    private void ensureUserExists(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId);
        }
    }
    // 10. Sort tasks and convert them into response DTOs
    private List<TaskResponse> toSortedResponses(List<Task> tasks) {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getId))
                .map(TaskResponse::from)
                .toList();
    }
}
