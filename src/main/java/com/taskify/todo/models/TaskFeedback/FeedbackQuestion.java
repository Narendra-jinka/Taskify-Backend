package com.taskify.todo.models.TaskFeedback;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackQuestion {
    @NotBlank(message = "QuestionId must not be empty")
    private String questionId;
    @NotBlank(message = "Question must not be empty")
    private String question;
}
