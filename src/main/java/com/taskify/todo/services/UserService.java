package com.taskify.todo.services;

import com.taskify.todo.dtos.requestDtos.ChangePasswordDTO;
import com.taskify.todo.dtos.requestDtos.UpdateUserDTO;
import com.taskify.todo.dtos.responseDtos.UserResponseDTO;
import com.taskify.todo.exception.InvalidCredentialsException;
import com.taskify.todo.models.User;
import com.taskify.todo.repositorys.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;


    private User findAuthenticatedUser(){
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String email = authentication.getName();

        return userRepo.findByEmail(email).orElseThrow(()->
                new InvalidCredentialsException("The Auth Email is not found"));

    }

    public UserResponseDTO getCurrentUser(){
        User savedUser = findAuthenticatedUser();

        return new UserResponseDTO(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getBio(),
                savedUser.getRoles(),
                savedUser.getActive(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt()
        );
    }

    public UserResponseDTO updateCurrentUser(UpdateUserDTO req){
        User user = findAuthenticatedUser();

        user.setUsername(req.username());
        user.setBio(req.bio());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepo.save(user);

        return new UserResponseDTO(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getBio(),
                savedUser.getRoles(),
                savedUser.getActive(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt()
        );
    }

    public void deleteCurrentUser(){
        User user = findAuthenticatedUser();
        userRepo.delete(user);
    }

    public String changeUserPassword(ChangePasswordDTO changePasswordDTO){
        User user = findAuthenticatedUser();
        if(!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        if(!passwordEncoder.matches(changePasswordDTO.currentPassword(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid Current password");
        }

        if(passwordEncoder.matches(
                changePasswordDTO.newPassword(),
                user.getPassword()
        )){
            throw new InvalidCredentialsException("New password must be different from the current password");
        }

        user.setPassword(passwordEncoder.encode(changePasswordDTO.newPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepo.save(user);
        return "Password changed successfully";
    }
}
