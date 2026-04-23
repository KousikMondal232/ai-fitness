package com.fitness.userservice.dto;

import com.fitness.userservice.entity.userRole;
import lombok.Data;

@Data
public class UserResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private userRole role = userRole.USER;
}
