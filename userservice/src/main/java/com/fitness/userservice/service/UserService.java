package com.fitness.userservice.service;

import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.entity.User;
import com.fitness.userservice.repo.UserRepo;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
    private final UserRepo userRepo;
    private final ModelMapper modelMapper;
    public  UserResponse register(RegisterRequest registerRequest) {
        if(userRepo.existsByEmail(registerRequest.getEmail())){
            throw new IllegalArgumentException("Email already exist");
        }
        User user = modelMapper.map(registerRequest, User.class);
        User savedUser = userRepo.save(user);
        return modelMapper.map(savedUser, UserResponse.class);
    }

    public UserResponse getuser(String id) {
        User user= userRepo.findById(id)
                .orElseThrow(()-> new RuntimeException("User not found"));
        return modelMapper.map(user,UserResponse.class);
    }
}
