
package com.growfin.taskmanager.repository;

import com.growfin.taskmanager.model.Task;
import com.growfin.taskmanager.model.TaskStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TaskRepository {

    private final Map<Long, Task> tasks = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    // 1. Save a task
    public synchronized Task save(Task task) {
        if (task.getId() == null) {
            task.setId(idGenerator.incrementAndGet());
        };

        tasks.put(task.getId(), task);
        return task;
    }

    // 2. Find a task by ID
    public synchronized Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    // 3. Find all tasks
    public synchronized List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    // 4. Find tasks by status
    public synchronized List<Task> findByStatus(TaskStatus status) {
        return tasks.values().stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    // 5. Find tasks by user ID
    public synchronized List<Task> findByUserId(Long userId) {
        return tasks.values().stream()
                .filter(task -> task.getUserId().equals(userId))
                .toList();
    }

    // 6. Check whether a task exists
    public synchronized boolean existsById(Long id) {
        return tasks.containsKey(id);
    }

    // 7. Delete a task by ID
    public synchronized void deleteById(Long id) {
        tasks.remove(id);
    }

    // 8. Delete all tasks belonging to a user
    public synchronized void deleteByUserId(Long userId) {
        tasks.values().removeIf(
                task -> task.getUserId().equals(userId)
        );
    }
}
