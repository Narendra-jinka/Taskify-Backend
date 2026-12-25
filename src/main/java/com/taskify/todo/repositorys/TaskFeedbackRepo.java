package com.taskify.todo.repositorys;

import com.taskify.todo.models.TaskFeedback.TaskFeedback;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TaskFeedbackRepo extends MongoRepository<TaskFeedback, String> {

    Optional<TaskFeedback> findByTaskIdAndUserId(String taskId, String userId);

    boolean existsByTaskIdAndUserId(String taskId, String userId);

    List<TaskFeedback> findByUserIdAndTaskIdIn(String userId, Collection<String> taskIds);
}
