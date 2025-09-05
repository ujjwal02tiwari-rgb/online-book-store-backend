package com.ujjwal.obs.service;

import com.ujjwal.obs.dto.RegisterUserRequest;
import com.ujjwal.obs.dto.UserResponse;
import com.ujjwal.obs.entity.User;

public interface UserService {
    UserResponse register(RegisterUserRequest req);
    User getById(Long id);
}
