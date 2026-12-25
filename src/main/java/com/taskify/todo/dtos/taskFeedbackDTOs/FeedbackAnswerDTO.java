package com.taskify.todo.dtos.taskFeedbackDTOs;

import jakarta.validation.constraints.NotBlank;

public record FeedbackAnswerDTO(
        @NotBlank(message = "QuestionId must not be empty")
        String questionId,

        @NotBlank(message = "Answer must not be empty")
        String answer
) {
}
