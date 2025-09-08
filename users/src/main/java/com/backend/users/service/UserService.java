package com.backend.users.service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository repository;
    private final UserMapper mapper;

    public UserService(UserRepository repository, UserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public UserDto register(UserDto user) {
        if (repository.existsUserByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username is already in use");
        }

        if (repository.existsUserByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        User newUser = User.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .build();

        User savedUser = repository.save(newUser);
        UserDto dto = mapper.toUserDto(savedUser);
        return dto;
    }
}
