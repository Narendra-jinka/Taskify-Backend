package com.taskify.todo.dtos.responseDtos;

import java.util.List;

public record GeneratedTaskDescriptionResponse(
        String title,
        String detailedDescription,
        List<String> acceptanceCriteria,
        List<String> implementationSteps,
        String priority,
        String estimatedEffort,
        List<String> assumptions
) {
}
