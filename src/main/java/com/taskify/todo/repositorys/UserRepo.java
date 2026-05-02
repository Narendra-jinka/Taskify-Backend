package com.taskify.todo.repositorys;

import com.taskify.todo.models.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends MongoRepository<User,String> {
    boolean existsByEmail(String email);
}
