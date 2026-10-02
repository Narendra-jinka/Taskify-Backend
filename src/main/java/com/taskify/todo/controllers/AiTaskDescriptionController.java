package com.taskify.todo.controllers;

import com.taskify.todo.dtos.requestDtos.GenerateTaskDescriptionRequest;
import com.taskify.todo.dtos.responseDtos.GeneratedTaskDescriptionResponse;
import com.taskify.todo.services.TaskDescriptionGeneratorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/ai/task-descriptions")
public class AiTaskDescriptionController {

    private final TaskDescriptionGeneratorService generatorService;

    public AiTaskDescriptionController(TaskDescriptionGeneratorService generatorService) {
        this.generatorService = generatorService;
    }

    @PostMapping
    public ResponseEntity<GeneratedTaskDescriptionResponse> generate(
            @RequestBody GenerateTaskDescriptionRequest request) {
        return ResponseEntity.ok(generatorService.generate(request.input()));
    }

    @GetMapping("/test-gemini")
    public String testGemini() {

        RestClient client = RestClient.create();

        return client.get()
                .uri("https://generativelanguage.googleapis.com")
                .retrieve()
                .body(String.class);
    }
}
