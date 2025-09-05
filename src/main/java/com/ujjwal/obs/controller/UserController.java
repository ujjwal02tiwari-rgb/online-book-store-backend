package com.ujjwal.obs.controller;

import com.ujjwal.obs.dto.RegisterUserRequest;
import com.ujjwal.obs.dto.UserResponse;
import com.ujjwal.obs.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterUserRequest req) {
        return userService.register(req);
    }
}
