package com.taskify.todo.dtos.TaskDTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;


public record TaskDescriptionDTO(
        @NotBlank(message = "Detailed description cannot be empty")
        String detailedDescription,

        @NotEmpty(message = "Acceptance criteria cannot be empty")
        List<@NotBlank String> acceptanceCriteria,

        @NotEmpty(message = "Implementation steps cannot be empty")
        List<@NotBlank String> implementationSteps,

        @NotBlank(message = "Estimated effort cannot be empty")
        String estimatedEffort,

        List<@NotBlank String> assumptions
) {
}
