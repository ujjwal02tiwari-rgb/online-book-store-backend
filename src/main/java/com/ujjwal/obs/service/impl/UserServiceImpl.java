package com.ujjwal.obs.service.impl;

import com.ujjwal.obs.dto.RegisterUserRequest;
import com.ujjwal.obs.dto.UserResponse;
import com.ujjwal.obs.entity.User;
import com.ujjwal.obs.exception.BadRequestException;
import com.ujjwal.obs.exception.NotFoundException;
import com.ujjwal.obs.repository.UserRepository;
import com.ujjwal.obs.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Override
    public UserResponse register(RegisterUserRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        User u = new User();
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        User saved = userRepository.save(u);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getCreatedAt());
    }

    @Override
    public User getById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
