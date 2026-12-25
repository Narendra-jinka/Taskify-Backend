package com.taskify.todo.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskify.todo.config.GeminiProperties;
import com.taskify.todo.dtos.taskFeedbackDTOs.*;
import com.taskify.todo.exception.InvalidCredentialsException;
import com.taskify.todo.models.Task;
import com.taskify.todo.models.TaskFeedback.FeedbackAnswer;
import com.taskify.todo.models.TaskFeedback.FeedbackEvaluation;
import com.taskify.todo.models.TaskFeedback.FeedbackQuestion;
import com.taskify.todo.models.TaskFeedback.TaskFeedback;
import com.taskify.todo.models.TaskStatus;
import com.taskify.todo.models.User;
import com.taskify.todo.repositorys.TaskFeedbackRepo;
import com.taskify.todo.repositorys.TaskRepo;
import com.taskify.todo.repositorys.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskFeedbackService {

    private final TaskRepo taskRepo;
    private final UserRepo userRepo;
    private final RestClient geminiRestClient;
    private final GeminiProperties properties;
    private final ObjectMapper objectMapper;
    private final TaskFeedbackRepo taskFeedbackRepo;

    private User findAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = authentication.getName();

        return userRepo.findByEmail(email).orElseThrow(() ->
                new InvalidCredentialsException("The Auth Email is not found"));

    }


    public GenerateFeedbackQuestionsResponseDTO generateQuestions(String taskId) {

        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        Task task = taskRepo.findByIdAndUserId(taskId, user.getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (task.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new RuntimeException("Task is not in progress");
        }

        String instructions = """
            You are an AI task completion reviewer.

            Your responsibility is to generate 3 to 5 meaningful
            follow-up questions for a user who has completed a task.

            Generate questions based on the task title and description.

            Questions should help understand:
            1. How the user completed the task.
            2. Challenges faced during implementation.
            3. Approaches or techniques used.
            4. Whether the expected outcome was achieved.
            5. Possible improvements, where relevant.

            Do not generate generic questions.
            Make every question relevant to the actual task.

            Generate unique question IDs such as Q1, Q2, Q3.
            Return only structured JSON matching the provided schema.
            """;

        String taskDetails = """
            Task Title: %s

            Detailed Description: %s

            Acceptance Criteria: %s

            Implementation Steps: %s

            Estimated Effort: %s

            Assumptions: %s
            """.formatted(
                task.getTitle(),
                task.getDescription().getDetailedDescription(),
                task.getDescription().getAcceptanceCriteria(),
                task.getDescription().getImplementationSteps(),
                task.getDescription().getEstimatedEffort(),
                task.getDescription().getAssumptions()
        );

        Map<String, Object> request = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of(
                                                "text",
                                                instructions + "\n\n" + taskDetails
                                        )
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", Map.of(
                                "type", "OBJECT",
                                "properties", Map.of(
                                        "questions", Map.of(
                                                "type", "ARRAY",
                                                "items", Map.of(
                                                        "type", "OBJECT",
                                                        "properties", Map.of(
                                                                "questionId",
                                                                Map.of("type", "STRING"),
                                                                "question",
                                                                Map.of("type", "STRING")
                                                        ),
                                                        "required",
                                                        List.of("questionId", "question")
                                                )
                                        )
                                ),
                                "required", List.of("questions")
                        )
                )
        );

        try {

            JsonNode response = geminiRestClient.post()
                    .uri("/models/" + properties.model() + ":generateContent")
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);

            String outputText = response
                    .path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText();

            if (outputText.isBlank()) {
                throw new IllegalStateException(
                        "Gemini returned no feedback questions"
                );
            }

            return objectMapper.readValue(
                    outputText,
                    GenerateFeedbackQuestionsResponseDTO.class
            );

        } catch (RestClientResponseException ex) {

            throw new IllegalStateException(
                    "Gemini request failed: " + ex.getStatusCode(),
                    ex
            );

        } catch (Exception ex) {

            if (ex instanceof IllegalStateException) {
                throw (IllegalStateException) ex;
            }

            throw new IllegalStateException(
                    "Could not process Gemini response: " + ex.getMessage(),
                    ex
            );
        }
    }


    public FeedbackEvaluationDTO evaluateAnswers(
            String taskId,
            SubmitFeedbackAnswersRequestDTO request) {

        User user = findAuthenticatedUser();

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        Task task = taskRepo.findByIdAndUserId(taskId, user.getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (task.getStatus() != TaskStatus.IN_PROGRESS) {
            throw new RuntimeException("Task is not in progress");
        }

        if (taskFeedbackRepo.existsByTaskIdAndUserId(taskId, user.getId())) {
            throw new RuntimeException("Feedback already submitted for this task");
        }

        validateFeedbackSubmission(request);

        if (task.getDescription() == null) {
            throw new IllegalStateException("Task description is missing");
        }

        String questions = request.questions().stream()
                .map(q -> q.questionId() + ": " + q.question())
                .collect(Collectors.joining("\n"));

        String answers = request.answers().stream()
                .map(a -> a.questionId() + ": " + a.answer())
                .collect(Collectors.joining("\n"));

        String instructions = """
            You are an AI task completion evaluator.

            Evaluate the user's work based on the original task details
            and the answers provided by the user.

            Provide constructive, specific and practical feedback.

            Identify:
            1. Strengths demonstrated by the user.
            2. Areas that need improvement.
            3. Actionable suggestions for future improvement.
            4. An overall assessment of the completed task.

            Do not invent accomplishments or assume that an acceptance
            criterion was achieved without supporting evidence.

            Be honest, constructive and encouraging.

            Return only structured JSON matching the provided schema.
            """;

        String taskDetails = """
            Task Title: %s

            Detailed Description: %s

            Acceptance Criteria: %s

            Implementation Steps: %s

            Estimated Effort: %s

            Assumptions: %s

            Follow-up Questions:
            %s

            User Answers:
            %s
            """.formatted(
                task.getTitle(),
                task.getDescription().getDetailedDescription(),
                task.getDescription().getAcceptanceCriteria(),
                task.getDescription().getImplementationSteps(),
                task.getDescription().getEstimatedEffort(),
                task.getDescription().getAssumptions(),
                questions,
                answers
        );

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of(
                                                "text",
                                                instructions + "\n\n" + taskDetails
                                        )
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", feedbackEvaluationSchema()
                )
        );

        try {

            JsonNode response = geminiRestClient.post()
                    .uri("/models/" + properties.model() + ":generateContent")
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

            String outputText = response
                    .path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText();

            if (outputText.isBlank()) {
                throw new IllegalStateException(
                        "Gemini returned no feedback evaluation"
                );
            }

            FeedbackEvaluationDTO evaluation = objectMapper.readValue(
                    outputText,
                    FeedbackEvaluationDTO.class
            );

            if (evaluation.overallFeedback() == null
                    || evaluation.overallFeedback().isBlank()) {
                throw new IllegalStateException(
                        "Gemini returned an incomplete evaluation"
                );
            }

            // Prepare feedback document

            Instant now = Instant.now();

            TaskFeedback feedback = new TaskFeedback();

            feedback.setTaskId(task.getId());
            feedback.setUserId(user.getId());

            feedback.setQuestions(
                    request.questions().stream()
                            .map(q -> new FeedbackQuestion(
                                    q.questionId(),
                                    q.question()
                            ))
                            .toList()
            );

            feedback.setAnswers(
                    request.answers().stream()
                            .map(a -> new FeedbackAnswer(
                                    a.questionId(),
                                    a.answer()
                            ))
                            .toList()
            );

            feedback.setEvaluation(
                    new FeedbackEvaluation(
                            evaluation.strengths(),
                            evaluation.areasForImprovement(),
                            evaluation.suggestions(),
                            evaluation.overallFeedback()
                    )
            );

            feedback.setCreatedAt(now);
            feedback.setUpdatedAt(now);

            // Persist feedback
            taskFeedbackRepo.save(feedback);

            // Complete task only after successful evaluation and feedback save
            task.setStatus(TaskStatus.COMPLETED);
            task.setUpdatedAt(now);

            taskRepo.save(task);

            return evaluation;

        } catch (RestClientResponseException ex) {

            throw new IllegalStateException(
                    "Gemini request failed: " + ex.getStatusCode(),
                    ex
            );

        } catch (Exception ex) {

            if (ex instanceof IllegalStateException) {
                throw (IllegalStateException) ex;
            }

            throw new IllegalStateException(
                    "Could not process feedback evaluation: " + ex.getMessage(),
                    ex
            );
        }
    }

    private Map<String, Object> feedbackEvaluationSchema() {

        return Map.of(
                "type", "OBJECT",

                "properties", Map.of(
                        "strengths", stringArraySchema(),
                        "areasForImprovement", stringArraySchema(),
                        "suggestions", stringArraySchema(),
                        "overallFeedback", Map.of(
                                "type", "STRING"
                        )
                ),

                "required", List.of(
                        "strengths",
                        "areasForImprovement",
                        "suggestions",
                        "overallFeedback"
                )
        );
    }

    private Map<String, Object> stringArraySchema() {

        return Map.of(
                "type", "ARRAY",
                "items", Map.of(
                        "type", "STRING"
                )
        );
    }

    private void validateFeedbackSubmission(
            SubmitFeedbackAnswersRequestDTO request) {

        if (request == null
                || request.questions() == null
                || request.questions().isEmpty()
                || request.answers() == null
                || request.answers().isEmpty()) {

            throw new IllegalArgumentException(
                    "Questions and answers are required"
            );
        }

        Set<String> questionIds = new HashSet<>();

        for (FeedbackQuestionDTO question : request.questions()) {

            if (question == null
                    || question.questionId() == null
                    || question.questionId().isBlank()
                    || question.question() == null
                    || question.question().isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid feedback question"
                );
            }

            if (!questionIds.add(question.questionId())) {
                throw new IllegalArgumentException(
                        "Duplicate question ID found"
                );
            }
        }

        Set<String> answeredQuestionIds = new HashSet<>();

        for (FeedbackAnswerDTO answer : request.answers()) {

            if (answer == null
                    || answer.questionId() == null
                    || answer.questionId().isBlank()
                    || answer.answer() == null
                    || answer.answer().isBlank()) {

                throw new IllegalArgumentException(
                        "Invalid feedback answer"
                );
            }

            if (!questionIds.contains(answer.questionId())) {
                throw new IllegalArgumentException(
                        "Answer does not belong to a submitted question"
                );
            }

            if (!answeredQuestionIds.add(answer.questionId())) {
                throw new IllegalArgumentException(
                        "Duplicate answer found for a question"
                );
            }
        }

        if (!questionIds.equals(answeredQuestionIds)) {
            throw new IllegalArgumentException(
                    "Every question must have exactly one answer"
            );
        }
    }


}
