package com.taskify.todo.dtos.responseDtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDTO {
    private String id;
    private String username;
    private String email;
    private String bio;
    private Boolean isActive;
}
