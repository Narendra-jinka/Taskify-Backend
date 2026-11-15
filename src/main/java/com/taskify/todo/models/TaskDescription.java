package com.taskify.todo.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskDescription {

    @NotBlank(message = "Detailed description cannot be empty")
    private String detailedDescription;

    private List<String> acceptanceCriteria;

    private List<String> implementationSteps;

    private String estimatedEffort;

    private List<String> assumptions;
}
