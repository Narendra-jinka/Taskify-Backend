package com.taskify.todo.models;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    private String id;                  // MongoDB ID

    private String username;            // display name
    private String email;               // login email (unique)
    private String password;            // hashed password

    private String bio;                 // optional

    private LocalDateTime createdAt;    // account created time
    private LocalDateTime updatedAt;    // last update

    private Boolean active;           // active/disabled account
}
