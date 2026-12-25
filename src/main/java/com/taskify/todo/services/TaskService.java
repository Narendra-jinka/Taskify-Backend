package com.taskify.todo.services;

import com.taskify.todo.dtos.TaskDTOs.TaskDescriptionDTO;
import com.taskify.todo.dtos.TaskDTOs.TaskRequestDTO;
import com.taskify.todo.dtos.TaskDTOs.TaskResponseDTO;
import com.taskify.todo.dtos.TaskDTOs.UpdateTaskRequestDTO;
import com.taskify.todo.dtos.taskFeedbackDTOs.TaskFeedbackSummaryDTO;
import com.taskify.todo.exception.InvalidCredentialsException;
import com.taskify.todo.models.Task;
import com.taskify.todo.models.TaskDescription;
import com.taskify.todo.models.TaskFeedback.FeedbackEvaluation;
import com.taskify.todo.models.TaskFeedback.TaskFeedback;
import com.taskify.todo.models.TaskStatus;
import com.taskify.todo.models.User;
import com.taskify.todo.repositorys.TaskFeedbackRepo;
import com.taskify.todo.repositorys.TaskRepo;
import com.taskify.todo.repositorys.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepo taskRepo;
    private final UserRepo userRepo;
    private final TaskFeedbackRepo taskFeedbackRepo;


    private User findAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = authentication.getName();

        return userRepo.findByEmail(email).orElseThrow(() ->
                new InvalidCredentialsException("The Auth Email is not found"));

    }

    public TaskResponseDTO createTask(TaskRequestDTO request) {
        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        Instant now = Instant.now();
        Task task = new Task();

        task.setTitle(request.title());
        task.setDescription(toTaskDescription(request.description()));
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setUserId(user.getId());
        task.setNotificationEnabled(request.notificationEnabled());
        task.setStatus(TaskStatus.TODO);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        Task saveTask = taskRepo.save(task);

        return new TaskResponseDTO(
                saveTask.getId(),
                saveTask.getTitle(),
                toTaskDescriptionDTO(saveTask.getDescription()),
                saveTask.getStatus(),
                saveTask.getPriority(),
                saveTask.getDueDate(),
                saveTask.isNotificationEnabled(),
                saveTask.getCreatedAt(),
                saveTask.getUpdatedAt(),
                null
        );
    }

    public TaskResponseDTO getTaskById(String taskId) {
        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        Task task = taskRepo.findByIdAndUserId(taskId, user.getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                toTaskDescriptionDTO(task.getDescription()),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.isNotificationEnabled(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                null
        );
    }

    public Page<TaskResponseDTO> getActiveTasks(Pageable pageable) {
        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        List<TaskStatus> activeStatuses = List.of(
                TaskStatus.TODO,
                TaskStatus.IN_PROGRESS
        );

        Page<Task> tasks = taskRepo.findByUserIdAndStatusIn(
                user.getId(),
                activeStatuses,
                pageable);

        return tasks.map(task -> new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                toTaskDescriptionDTO(task.getDescription()),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.isNotificationEnabled(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                null
        ));

    }

    public Page<TaskResponseDTO> getCompletedTasks(Pageable pageable) {
        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        List<TaskStatus> CompletedStatus = List.of(
                TaskStatus.COMPLETED
        );

        Page<Task> tasks = taskRepo.findByUserIdAndStatusIn(
                user.getId(),
                CompletedStatus,
                pageable);

        List<String> taskIds = tasks.getContent()
                .stream()
                .map(Task::getId)
                .toList();

        List<TaskFeedback> taskFeedbacks = taskFeedbackRepo.
                findByUserIdAndTaskIdIn(user.getId(), taskIds);

        // changing the list to map for faster searching
        Map<String,TaskFeedback> feedbackMap = taskFeedbacks
                .stream()
                .collect(Collectors.toMap(
                        TaskFeedback::getTaskId,
                        feedback -> feedback
                ));

        return tasks.map(task -> {

            TaskFeedback feedback = feedbackMap.get(task.getId());

            TaskFeedbackSummaryDTO feedbackDTO = null;

            if (feedback != null && feedback.getEvaluation() != null) {

                FeedbackEvaluation evaluation = feedback.getEvaluation();

                feedbackDTO = new TaskFeedbackSummaryDTO(
                        evaluation.getStrengths(),
                        evaluation.getAreasForImprovement(),
                        evaluation.getSuggestions(),
                        evaluation.getOverallFeedback()
                );
            }

            return new TaskResponseDTO(
                    task.getId(),
                    task.getTitle(),
                    toTaskDescriptionDTO(task.getDescription()),
                    task.getStatus(),
                    task.getPriority(),
                    task.getDueDate(),
                    task.isNotificationEnabled(),
                    task.getCreatedAt(),
                    task.getUpdatedAt(),
                    feedbackDTO
            );
        });

    }

    public TaskResponseDTO updateTask(String taskId, UpdateTaskRequestDTO request) {
        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        Task task = taskRepo.findByIdAndUserId(taskId, user.getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (request.title() != null) {
            if (request.title().isBlank()) {
                throw new IllegalArgumentException(
                        "Title cannot be empty"
                );
            }

            task.setTitle(request.title());
        }

        if (request.description() != null) {
            task.setDescription(
                    toTaskDescription(request.description())
            );
        }

        if (request.priority() != null) {
            task.setPriority(request.priority());
        }

        if (request.notificationEnabled() != null) {
            task.setNotificationEnabled(
                    request.notificationEnabled()
            );
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }

        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }

        task.setUpdatedAt(Instant.now());

        Task savedTask = taskRepo.save(task);

        return new TaskResponseDTO(
                savedTask.getId(),
                savedTask.getTitle(),
                toTaskDescriptionDTO(savedTask.getDescription()),
                savedTask.getStatus(),
                savedTask.getPriority(),
                savedTask.getDueDate(),
                savedTask.isNotificationEnabled(),
                savedTask.getCreatedAt(),
                savedTask.getUpdatedAt(),
                null
        );
    }

    public void deleteTask(String taskId) {

        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        Task task = taskRepo.findByIdAndUserId(
                taskId,
                user.getId()
        ).orElseThrow(() ->
                new RuntimeException("Task not found")
        );

        taskRepo.delete(task);
    }

    private TaskDescription toTaskDescription(TaskDescriptionDTO dto) {

        return new TaskDescription(
                dto.detailedDescription(),
                dto.acceptanceCriteria(),
                dto.implementationSteps(),
                dto.estimatedEffort(),
                dto.assumptions()
        );


    }

    private TaskDescriptionDTO toTaskDescriptionDTO(TaskDescription description) {

        return new TaskDescriptionDTO(
                description.getDetailedDescription(),
                description.getAcceptanceCriteria(),
                description.getImplementationSteps(),
                description.getEstimatedEffort(),
                description.getAssumptions()
        );
    }
}
