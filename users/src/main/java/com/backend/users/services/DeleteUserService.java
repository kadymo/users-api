package com.backend.users.services;

import com.backend.users.repository.UserRepository;

import org.springframework.stereotype.Service;
import com.backend.users.exceptions.*;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DeleteUserService {

    private final UserRepository repository;

    public DeleteUserService(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void delete(String id) {

        if (!repository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public void deleteMultiple(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("The list of IDs cannot be null or empty.");
        }

        for (String id : ids) {
            if (!repository.existsById(id)) {
                throw new UserNotFoundException("User not found with id: " + id);
            }
        }

        repository.deleteAllById(ids);

    }
}
