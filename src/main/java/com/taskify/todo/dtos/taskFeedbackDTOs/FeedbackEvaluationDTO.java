package com.taskify.todo.dtos.taskFeedbackDTOs;

import java.util.List;

public record FeedbackEvaluationDTO(
        List<String> strengths,

        List<String> areasForImprovement,

        List<String> suggestions,

        String overallFeedback
) {
}
