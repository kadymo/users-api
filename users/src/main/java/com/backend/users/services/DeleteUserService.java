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
    public void delete(UUID id) {

        if (!repository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public void deleteMultiple(List<UUID> ids) {
        repository.deleteAllById(ids);
    }
}
