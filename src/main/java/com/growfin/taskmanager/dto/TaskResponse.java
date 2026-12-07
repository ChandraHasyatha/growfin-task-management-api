
package com.growfin.taskmanager.dto;
import com.growfin.taskmanager.model.Task;
import com.growfin.taskmanager.model.TaskStatus;
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Long userId
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId()
        );
    }
}
