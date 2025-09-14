package com.backend.users.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.users.domain.dto.UserDto;
import com.backend.users.services.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final CreateUserService createUserService;
    private final DeleteUserService deleteService;

    public UserController(CreateUserService createUserService, DeleteUserService deleteService) {
        this.createUserService = createUserService;
        this.deleteService = deleteService;
    }

    // POST URL
    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto user) {
        UserDto createdUser = createUserService.createUser(user);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/users/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdUser);
    }

    // DELETE URL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        deleteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // DELETES URL
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteMultipleUsers(@RequestBody List<UUID> ids) {
        deleteService.deleteMultiple(ids);
        return ResponseEntity.noContent().build();
    }
}
