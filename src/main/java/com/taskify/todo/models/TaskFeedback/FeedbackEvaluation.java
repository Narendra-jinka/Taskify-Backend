package com.taskify.todo.models.TaskFeedback;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackEvaluation {

    private List<String> strengths;

    private List<String> areasForImprovement;

    private List<String> suggestions;

    private String overallFeedback;
}
