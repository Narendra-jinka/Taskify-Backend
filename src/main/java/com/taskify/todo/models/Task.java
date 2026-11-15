package com.taskify.todo.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "tasks")
@Data
@CompoundIndex(
        name = "user_createdAt_idx",
        def = "{'userId': 1, 'createdAt': -1}"
)
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    private String id;

    private String title;

    private TaskDescription description;

    private String userId;

    private TaskStatus status;

    private TaskPriority priority;

    private Instant dueDate;

    private boolean notificationEnabled;

    private Instant createdAt;

    private Instant updatedAt;
}
