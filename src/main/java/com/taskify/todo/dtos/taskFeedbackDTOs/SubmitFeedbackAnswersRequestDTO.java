package com.taskify.todo.dtos.taskFeedbackDTOs;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SubmitFeedbackAnswersRequestDTO(
        @NotEmpty(message = "Questions must not be empty")
        @Valid
        List<FeedbackQuestionDTO> questions,
        @NotEmpty(message = "Answers must not be empty")
        @Valid
        List<FeedbackAnswerDTO> answers
) {
}
