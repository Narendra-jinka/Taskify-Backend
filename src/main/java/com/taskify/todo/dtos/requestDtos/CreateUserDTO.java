package com.taskify.todo.dtos.requestDtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserDTO (
        @NotBlank(message = "Username is Required ")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,
        @NotBlank(message = "Email is Required")
        @Email(message = "please provide a valid Email Address")
        String email,
        @NotBlank(message = "Password is Required")
        @Size(min = 8, max = 50, message = "password must be between 8 to 50 characters")
        String password,
        String bio
){

}
