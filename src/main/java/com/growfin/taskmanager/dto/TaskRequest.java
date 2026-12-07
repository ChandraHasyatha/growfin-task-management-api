
package com.growfin.taskmanager.dto;
import com.growfin.taskmanager.model.TaskStatus;
import jakarta.validation.constraints.*;
public record TaskRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must be at most 150 characters")
        String title,
        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,
        TaskStatus status,
        @NotNull(message = "User ID is required")
        @Positive(message = "User ID must be a positive number")
        Long userId
) {
}
