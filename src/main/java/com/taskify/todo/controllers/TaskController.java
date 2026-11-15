package com.taskify.todo.controllers;

import com.taskify.todo.dtos.TaskDTOs.TaskRequestDTO;
import com.taskify.todo.dtos.TaskDTOs.TaskResponseDTO;
import com.taskify.todo.dtos.TaskDTOs.UpdateTaskRequestDTO;
import com.taskify.todo.services.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @PostMapping("/createTask")
    public ResponseEntity<TaskResponseDTO> createTask(@Valid
                                                            @RequestBody
                                                      TaskRequestDTO request) {
        TaskResponseDTO response = taskService.createTask(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(@PathVariable String id) {
        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    @GetMapping("/active")
    public ResponseEntity<Page<TaskResponseDTO>> getActiveTasks(
            @PageableDefault(
                    size = 10,
                    sort = {"createdAt", "id"},
                    direction = Sort.Direction.DESC
            )
            Pageable pageable){

        Page<TaskResponseDTO> response = taskService.getActiveTasks(pageable);

        return ResponseEntity.ok(response);

    }

    @GetMapping("/completed")
    public ResponseEntity<Page<TaskResponseDTO>> getCompletedTasks(
            @PageableDefault(
                    size = 10,
                    sort = {"createdAt", "id"},
                    direction = Sort.Direction.DESC
            )
            Pageable pageable){

        Page<TaskResponseDTO> response = taskService.getCompletedTasks(pageable);

        return ResponseEntity.ok(response);

    }

    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable String id,
            @Valid @RequestBody UpdateTaskRequestDTO request
    ) {

        TaskResponseDTO response = taskService.updateTask(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable String id) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }
}
