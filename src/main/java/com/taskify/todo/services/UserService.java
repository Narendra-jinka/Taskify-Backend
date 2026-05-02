package com.taskify.todo.services;

import com.taskify.todo.dtos.requestDtos.CreateUserDTO;
import com.taskify.todo.dtos.requestDtos.UpdateUserDTO;
import com.taskify.todo.dtos.responseDtos.UserResponseDTO;
import com.taskify.todo.models.User;
import com.taskify.todo.repositorys.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public Optional<UserResponseDTO> getUserById(String id) {
        return userRepo.findById(id)
                .map(this::mapToResponse);
    }

    public UserResponseDTO createUser(CreateUserDTO dto) {

        if (userRepo.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists, please try another one");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setBio(dto.getBio());
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        return mapToResponse(userRepo.save(user));
    }

    public UserResponseDTO updateUser(String id, UpdateUserDTO dto) {

        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (dto.getEmail() != null &&
                !dto.getEmail().equals(user.getEmail()) &&
                userRepo.existsByEmail(dto.getEmail())) {

            throw new RuntimeException("Email already exists please try another one");
        }

        if (dto.getUsername() != null)
            user.setUsername(dto.getUsername());

        if (dto.getEmail() != null)
            user.setEmail(dto.getEmail());

        if (dto.getPassword() != null)
            user.setPassword(passwordEncoder.encode(dto.getPassword()));

        if (dto.getBio() != null)
            user.setBio(dto.getBio());

        if (dto.getActive() != null)
            user.setActive(dto.getActive());

        user.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(userRepo.save(user));
    }


    public void deleteUserById(String id) {

        User user = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepo.delete(user);
    }


    private UserResponseDTO mapToResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getBio(),
                user.getActive()
        );
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepo.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}