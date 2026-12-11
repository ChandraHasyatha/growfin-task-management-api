
package com.growfin.taskmanager.dto;

import com.growfin.taskmanager.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(
        @NotNull(message = "Status is required")
        TaskStatus status
) {
}

