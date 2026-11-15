package com.taskify.todo.controllers;

import com.taskify.todo.dtos.requestDtos.ChangePasswordDTO;
import com.taskify.todo.dtos.requestDtos.UpdateUserDTO;
import com.taskify.todo.dtos.responseDtos.UserResponseDTO;
import com.taskify.todo.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/user")
    public ResponseEntity<UserResponseDTO> getUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    @PatchMapping("/user")
    public ResponseEntity<UserResponseDTO> updateUser(@Valid @RequestBody UpdateUserDTO updateUserDTO) {
        return ResponseEntity.ok(userService.updateCurrentUser(updateUserDTO));
    }

    @DeleteMapping("/user")
    public ResponseEntity<Void> deleteUser(){
        userService.deleteCurrentUser();
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/changePassword")
    public ResponseEntity<String> changePassword(@Valid @RequestBody ChangePasswordDTO changePasswordDTO) {
        return ResponseEntity.ok(userService.changeUserPassword(changePasswordDTO));
    }

}
