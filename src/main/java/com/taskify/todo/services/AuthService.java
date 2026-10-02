package com.taskify.todo.services;

import com.taskify.todo.dtos.requestDtos.CreateUserDTO;
import com.taskify.todo.dtos.requestDtos.LoginDTO;
import com.taskify.todo.dtos.responseDtos.UserResponseDTO;
import com.taskify.todo.exception.InvalidCredentialsException;
import com.taskify.todo.models.User;
import com.taskify.todo.repositorys.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserResponseDTO registerUser(CreateUserDTO req) {

        String email = req.email().trim().toLowerCase();
        if(userRepo.existsByEmail(email)) {
            throw new IllegalArgumentException("User already exists with this email");
        }

        User user = User.builder()
                .username(req.username().trim())
                .email(email)
                .password(passwordEncoder.encode(req.password()))
                .bio(req.bio().trim())
                .active(true)
                .roles(Set.of("USER"))
                .build();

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

    public String login(LoginDTO req) {

        User user = userRepo.findByEmail(req.email())
                .orElseThrow(()-> new InvalidCredentialsException("Invalid email"));

        if(!Boolean.TRUE.equals(user.getActive())) {
            throw new RuntimeException("User is not active");
        }

        if(!passwordEncoder.matches(req.password(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid password");
        }

        return jwtService.generateAccessToken(user.getId(), user.getEmail());
    }
}
