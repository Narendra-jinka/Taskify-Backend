package com.taskify.todo.dtos.requestDtos;


import jakarta.validation.constraints.Size;

public record UpdateUserDTO(
        @Size(min = 3, max =50 ,
                message = "Username must be between 3 to 50 Characters")
        String username,
        String bio
) {
}
