
package com.growfin.taskmanager.dto;

import com.growfin.taskmanager.model.Task;
import com.growfin.taskmanager.model.TaskStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public record TaskResponse(
        Integer id,
        String title,
        String description,
        TaskStatus status,
        Integer userId,
        LocalDate dueDate,
        LocalTime dueTime,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUser().getId(),
                task.getDueDate(),
                task.getDueTime(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}

