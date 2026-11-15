package com.taskify.todo.dtos.TaskDTOs;

import com.taskify.todo.models.TaskPriority;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record TaskRequestDTO(
        @NotBlank(message = "Title should not be empty")
        String title,
        @NotNull(message = "Description should not be empty")
        @Valid
        TaskDescriptionDTO description,
        TaskPriority priority,
        Instant dueDate,
        boolean notificationEnabled
) {
    // Compact Constructor
    public TaskRequestDTO {
        if(priority == null){
            priority =  TaskPriority.LOW;
        }
    }
}
