package com.taskify.todo.dtos.TaskDTOs;


import com.taskify.todo.dtos.taskFeedbackDTOs.TaskFeedbackSummaryDTO;
import com.taskify.todo.models.TaskPriority;
import com.taskify.todo.models.TaskStatus;

import java.time.Instant;

public record TaskResponseDTO(
        String id,
        String title,
        TaskDescriptionDTO description,
        TaskStatus status,
        TaskPriority priority,
        Instant dueDate,
        boolean notificationEnabled,
        Instant createdAt,
        Instant updatedAt,
        TaskFeedbackSummaryDTO feedback
) {
}
