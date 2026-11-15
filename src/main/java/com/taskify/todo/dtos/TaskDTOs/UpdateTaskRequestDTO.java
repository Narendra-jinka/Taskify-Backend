package com.taskify.todo.dtos.TaskDTOs;

import com.taskify.todo.models.TaskPriority;
import com.taskify.todo.models.TaskStatus;
import jakarta.validation.Valid;

import java.time.Instant;

public record UpdateTaskRequestDTO(

        String title,

        @Valid
        TaskDescriptionDTO description,

        TaskPriority priority,

        Instant dueDate,

        Boolean notificationEnabled,

        TaskStatus status

) {
}