package com.taskify.todo.dtos.taskFeedbackDTOs;

import java.util.List;

public record GenerateFeedbackQuestionsResponseDTO(
        List<FeedbackQuestionDTO> questions
) {
}
