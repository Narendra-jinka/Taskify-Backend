package com.taskify.todo.controllers;

import com.taskify.todo.dtos.requestDtos.CreateUserDTO;
import com.taskify.todo.dtos.requestDtos.LoginDTO;
import com.taskify.todo.dtos.responseDtos.UserResponseDTO;
import com.taskify.todo.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody CreateUserDTO req){
        UserResponseDTO res = authService.registerUser(req);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDTO req){
        String accessToken = authService.login(req);

        return ResponseEntity.ok(
                Map.of("accessToken",accessToken,
                        "tokenType", "Bearer")
        );
    }
}
