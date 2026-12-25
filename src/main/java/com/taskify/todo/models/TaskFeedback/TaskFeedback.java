package com.taskify.todo.models.TaskFeedback;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "task_feedback")
@Data
@CompoundIndex(
        name = "task_user_feedback_unique",
        def = "{'taskId': 1, 'userId': 1}",
        unique = true
)
@NoArgsConstructor
@AllArgsConstructor
public class TaskFeedback {

    @Id
    private String id;

    private String taskId;

    private String userId;

    private List<FeedbackQuestion> questions;

    private List<FeedbackAnswer> answers;

    private FeedbackEvaluation evaluation;

    private Instant createdAt;

    private Instant updatedAt;
}