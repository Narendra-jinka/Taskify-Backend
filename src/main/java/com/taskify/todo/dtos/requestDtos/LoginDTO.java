package com.taskify.todo.dtos.requestDtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record LoginDTO(
        @NotNull(message = "Email must not be Empty")
        @Email(message = "Please provide a valid Email Id")
        String email,
        @NotNull(message = "Password must not be Empty")
        String password
) {
}
