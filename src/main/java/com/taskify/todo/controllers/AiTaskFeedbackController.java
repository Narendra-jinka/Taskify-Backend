package com.taskify.todo.controllers;

import com.taskify.todo.dtos.taskFeedbackDTOs.FeedbackEvaluationDTO;
import com.taskify.todo.dtos.taskFeedbackDTOs.GenerateFeedbackQuestionsResponseDTO;
import com.taskify.todo.dtos.taskFeedbackDTOs.SubmitFeedbackAnswersRequestDTO;
import com.taskify.todo.services.TaskFeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks/{taskId}/feedback")
@RequiredArgsConstructor
public class AiTaskFeedbackController {
    private final TaskFeedbackService taskFeedbackService;
    @PostMapping("/questions")
    public ResponseEntity<GenerateFeedbackQuestionsResponseDTO> generateQuestions(
            @PathVariable String taskId) {

        return ResponseEntity.ok(
                taskFeedbackService.generateQuestions(taskId)
        );
    }

    @PostMapping("/evaluate")
    public ResponseEntity<FeedbackEvaluationDTO> evaluateAnswers(
            @PathVariable String taskId,
            @Valid @RequestBody SubmitFeedbackAnswersRequestDTO request) {

        return ResponseEntity.ok(
                taskFeedbackService.evaluateAnswers(taskId, request)
        );
    }
}
