package com.growfin.taskmanager.dto;

import com.growfin.taskmanager.model.TaskStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public record TaskRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        TaskStatus status,

        @NotNull(message = "User ID is required")
        @Positive(message = "User ID must be a positive number")
        Integer userId,

        // Optional. Format: "2026-12-20"
        @FutureOrPresent(message = "Due date must be today or a future date")
        LocalDate dueDate,

        // Optional. Format: HH:mm:ss (e.g. 14:30:00)
        LocalTime dueTime
) {
}

