package com.backend.users.services;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DeleteUserService {

    private final UserRepository repository;
    private final UserMapper mapper;

    public DeleteUserService(UserRepository repository, UserMapper mapper) {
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

    @Transactional
    public void delete(UUID id) {

        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("User not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public void deleteMultiple(List<UUID> ids) {
        repository.deleteAllById(ids);
    }
}
