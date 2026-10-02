package com.taskify.todo.dtos.responseDtos;


import java.time.LocalDateTime;
import java.util.Set;

public record UserResponseDTO(
      String id,
      String username,
      String email,
      String bio,
      Set<String> roles,
      boolean active,
      LocalDateTime createdAt,
      LocalDateTime updatedAt
) {

}
