package com.taskify.todo.repositorys;

import com.taskify.todo.models.Task;
import com.taskify.todo.models.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface TaskRepo extends MongoRepository<Task,String> {

    Optional<Task> findByIdAndUserId(String id,String userId);

    Page<Task> findByUserIdAndStatusIn(
            String userId,
            Collection<TaskStatus> statuses,
            Pageable pageable
    );

}
